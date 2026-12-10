; Oryvex SNI Modern Windows Installer (Inno Setup 6)
#ifndef VERSION
  #define VERSION "1.0.3"
#endif
#ifndef SOURCE_DIR
  #define SOURCE_DIR "..\..\dist\oryvex-sni-windows-amd64"
#endif
#ifndef OUT_DIR
  #define OUT_DIR "..\..\dist"
#endif
#ifndef OUT_BASE
  #define OUT_BASE "OryvexSNI-Setup-" + VERSION + "-x64"
#endif

[Setup]
AppId={{A3F19C42-8E17-4B05-9C6D-2A8E41F7B903}
AppName=Oryvex SNI
AppVersion={#VERSION}
AppVerName=Oryvex SNI {#VERSION}
AppPublisher=Oryvex
AppPublisherURL=https://github.com/TernuxPJ/OryvexSNI
AppSupportURL=https://github.com/TernuxPJ/OryvexSNI/issues
AppUpdatesURL=https://github.com/TernuxPJ/OryvexSNI/releases
DefaultDirName={autopf}\OryvexSNI
DefaultGroupName=Oryvex SNI
DisableProgramGroupPage=yes
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir={#OUT_DIR}
OutputBaseFilename={#OUT_BASE}
SetupIconFile=assets\app.ico
UninstallDisplayIcon={app}\oryvex-sni-ui.exe
WizardStyle=modern
WizardResizable=yes
WizardImageFile=assets\inno-welcome.bmp
WizardSmallImageFile=assets\inno-small.bmp
Compression=lzma2/max
SolidCompression=yes
CloseApplications=force
CloseApplicationsFilter=*.exe
RestartApplications=no
ChangesEnvironment=no
MinVersion=10.0

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "Create a &Desktop shortcut"; GroupDescription: "Additional shortcuts:"
Name: "defenderexcl"; Description: "Add Windows Defender exclusion for Oryvex SNI & WinDivert binaries (recommended)"; GroupDescription: "Performance & Compatibility:"

[Files]
Source: "{#SOURCE_DIR}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{autoprograms}\Oryvex SNI"; Filename: "{app}\oryvex-sni-ui.exe"
Name: "{autodesktop}\Oryvex SNI"; Filename: "{app}\oryvex-sni-ui.exe"; Tasks: desktopicon

[Run]
Filename: "powershell.exe"; Parameters: "-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command ""try {{ Add-MpPreference -ExclusionPath '{app}' -ErrorAction SilentlyContinue }} catch {{}}"""; Flags: runhidden waituntilterminated; Tasks: defenderexcl
Filename: "{app}\oryvex-sni-ui.exe"; Description: "Launch Oryvex SNI"; Flags: nowait postinstall skipifsilent shellexec

[UninstallRun]
Filename: "taskkill.exe"; Parameters: "/F /IM oryvex-sni-ui.exe /IM oryvex-sni.exe /IM xray.exe"; Flags: runhidden; RunOnceId: "KillOryvexSNIOnUninstall"
