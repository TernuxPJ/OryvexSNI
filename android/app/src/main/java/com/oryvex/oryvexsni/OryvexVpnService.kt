package com.oryvex.oryvexsni

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import hev.htproxy.TProxyService
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

class OryvexVpnService : VpnService() {
    companion object {
        private const val CHANNEL_ID = "oryvexsni_vpn"
        private const val NOTIF_ID = 2042
        const val ACTION_START = "com.oryvex.oryvexsni.START"
        const val ACTION_STOP = "com.oryvex.oryvexsni.STOP"
        const val SOCKS_PORT = 10808

        @Volatile var state: String = "disconnected"
        @Volatile var activeSummary: String = ""
        @Volatile var stateListener: ((String, String) -> Unit)? = null

        private fun updateState(newState: String, summary: String = "") {
            state = newState
            activeSummary = summary
            stateListener?.invoke(newState, summary)
        }

        fun start(ctx: Context, shareLink: String, sni: String, fragLen: String, fragInt: String) {
            val intent = Intent(ctx, OryvexVpnService::class.java).apply {
                action = ACTION_START
                putExtra("link", shareLink)
                putExtra("sni", sni)
                putExtra("fragLen", fragLen)
                putExtra("fragInt", fragInt)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ctx.startForegroundService(intent)
            } else {
                ctx.startService(intent)
            }
        }

        fun stop(ctx: Context) {
            ctx.startService(Intent(ctx, OryvexVpnService::class.java).apply { action = ACTION_STOP })
        }
    }

    private var xrayProc: Process? = null
    private var tunFd: ParcelFileDescriptor? = null
    @Volatile private var stopping = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            teardown()
            stopSelf()
            return START_NOT_STICKY
        }
        val link = intent?.getStringExtra("link") ?: ""
        val sni = intent?.getStringExtra("sni") ?: ""
        val fragLen = intent?.getStringExtra("fragLen") ?: "10-30"
        val fragInt = intent?.getStringExtra("fragInt") ?: "10-20"
        val mode = if (link.isNotBlank()) "Xray + Fragment" else "Direct TLS Fragment"
        startForegroundNotif("Connecting ($mode)...")
        startTunnel(link, sni, fragLen, fragInt, mode)
        return START_STICKY
    }

    private fun startForegroundNotif(text: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(NotificationManager::class.java)
            mgr.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "OryvexSNI VPN", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), piFlags)
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("OryvexSNI VPN")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
        startForeground(NOTIF_ID, notif)
    }

    private fun startTunnel(link: String, sni: String, fragLen: String, fragInt: String, mode: String) {
        teardown()
        stopping = false
        updateState("connecting", "Starting $mode...")

        Thread {
            try {
                val xrayBin = File(applicationInfo.nativeLibraryDir, "libxray.so")
                if (!xrayBin.exists()) {
                    LogBus.post("[error] libxray.so missing in ${applicationInfo.nativeLibraryDir}")
                    teardown()
                    stopSelf()
                    return@Thread
                }
                val cfgJson = XrayConfigBuilder.build(SOCKS_PORT, link, sni, fragLen, fragInt)
                val cfgFile = File(cacheDir, "xray-config.json")
                cfgFile.writeText(cfgJson)

                LogBus.post("[xray] Launching $mode (fragment=$fragLen ms=$fragInt)...")
                val proc = ProcessBuilder(xrayBin.absolutePath, "run", "-c", cfgFile.absolutePath)
                    .redirectErrorStream(true)
                    .start()
                xrayProc = proc

                Thread {
                    runCatching {
                        proc.inputStream.bufferedReader().useLines { lines ->
                            lines.forEach { LogBus.post("[xray] $it") }
                        }
                    }
                }.start()

                var ready = false
                for (i in 0 until 40) {
                    if (stopping) return@Thread
                    if (!isProcAlive(proc)) {
                        LogBus.post("[xray] Exited early (code=${proc.exitValue()})")
                        break
                    }
                    if (probePort("127.0.0.1", SOCKS_PORT)) {
                        ready = true
                        break
                    }
                    Thread.sleep(250)
                }
                if (!ready || stopping) {
                    LogBus.post("[vpn] Xray SOCKS5 port did not open.")
                    teardown()
                    stopSelf()
                    return@Thread
                }

                val builder = Builder()
                    .setSession("OryvexSNI")
                    .setMtu(8500)
                    .addAddress("10.241.0.1", 30)
                    .addRoute("0.0.0.0", 0)
                    .addDnsServer("1.1.1.1")
                    .addDnsServer("8.8.8.8")
                runCatching { builder.addDisallowedApplication(packageName) }

                val pfd = builder.establish()
                if (pfd == null) {
                    LogBus.post("[vpn] Failed to establish VpnService interface.")
                    teardown()
                    stopSelf()
                    return@Thread
                }
                tunFd = pfd

                val tproxyCfg = File(cacheDir, "tproxy.yml")
                tproxyCfg.writeText(
                    """
                    tunnel:
                      mtu: 8500
                    socks5:
                      port: $SOCKS_PORT
                      address: 127.0.0.1
                      udp: 'udp'
                    misc:
                      task-stack-size: 81920
                      connect-timeout: 5000
                      read-write-timeout: 60000
                      log-level: warn
                    """.trimIndent()
                )
                System.loadLibrary("hev-socks5-tunnel")
                if (!TProxyService.TProxyStartService(tproxyCfg.absolutePath, pfd.fd)) {
                    LogBus.post("[vpn] TProxyStartService failed.")
                    teardown()
                    stopSelf()
                    return@Thread
                }

                val summary = "Connected · $mode (VPN Active)"
                startForegroundNotif(summary)
                updateState("connected", summary)
                LogBus.post("[vpn] System-wide VPN active via Xray + hev-socks5-tunnel (API ${Build.VERSION.SDK_INT})")
            } catch (t: Throwable) {
                LogBus.post("[error] ${t.javaClass.simpleName}: ${t.message}")
                teardown()
                stopSelf()
            }
        }.start()
    }

    private fun isProcAlive(p: Process): Boolean =
        runCatching { p.exitValue(); false }.getOrDefault(true)

    private fun probePort(host: String, port: Int): Boolean =
        runCatching {
            Socket().use { s -> s.connect(InetSocketAddress(host, port), 250) }
            true
        }.getOrDefault(false)

    private fun teardown() {
        stopping = true
        runCatching { TProxyService.TProxyStopService() }
        runCatching { tunFd?.close() }
        tunFd = null
        runCatching { xrayProc?.destroy() }
        xrayProc = null
        updateState("disconnected", "Disconnected")
    }

    override fun onRevoke() {
        teardown()
        stopSelf()
        super.onRevoke()
    }

    override fun onDestroy() {
        teardown()
        super.onDestroy()
    }
}
