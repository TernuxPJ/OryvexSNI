; OryvexSNI Modern Windows Installer (Inno Setup 6)
#ifndef VERSION
  #define VERSION "1.0.0"
#endif
#ifndef SOURCE_DIR
  #define SOURCE_DIR "..\..\stage\sni-spoof-rs-windows-amd64"
#endif
#ifndef OUT_DIR
  #define OUT_DIR "..\..\dist"
#endif
#ifndef OUT_BASE
  #define OUT_BASE "OryvexSNI-Setup-" + VERSION + "-x64"
#endif

[Setup]
AppId={{B4E7C912-3A5D-4E88-9F21-7C6B1D4E8A3F}
AppName=OryvexSNI
AppVersion={#VERSION}
AppVerName=OryvexSNI {#VERSION}
AppPublisher=Oryvex
AppPublisherURL=https://github.com/TernuxPJ/OryvexSNI
AppSupportURL=https://github.com/TernuxPJ/OryvexSNI/issues
AppUpdatesURL=https://github.com/TernuxPJ/OryvexSNI/releases
DefaultDirName={autopf}\OryvexSNI
DefaultGroupName=OryvexSNI
UsePreviousAppDir=yes
DisableWelcomePage=no
DisableDirPage=no
DisableReadyPage=no
DisableFinishedPage=no
DisableProgramGroupPage=yes
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir={#OUT_DIR}
OutputBaseFilename={#OUT_BASE}
SetupIconFile=assets\app.ico
UninstallDisplayIcon={app}\oryvexsni.ico
WizardStyle=modern
WizardResizable=yes
WizardImageStretch=yes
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
Name: "defenderexcl"; Description: "Add Windows Defender exclusion for OryvexSNI & WinDivert/Xray binaries (recommended)"; GroupDescription: "Performance & Compatibility:"

[Files]
Source: "{#SOURCE_DIR}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "assets\app.ico"; DestDir: "{app}"; DestName: "oryvexsni.ico"; Flags: ignoreversion

[Icons]
Name: "{autoprograms}\OryvexSNI"; Filename: "{app}\sni-spoof-rs-ui.exe"; IconFilename: "{app}\oryvexsni.ico"
Name: "{autodesktop}\OryvexSNI"; Filename: "{app}\sni-spoof-rs-ui.exe"; IconFilename: "{app}\oryvexsni.ico"; Tasks: desktopicon

[Run]
Filename: "powershell.exe"; Parameters: "-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command ""try {{ Add-MpPreference -ExclusionPath '{app}' -ErrorAction SilentlyContinue }} catch {{}}"""; Flags: runhidden waituntilterminated; Tasks: defenderexcl
Filename: "{app}\sni-spoof-rs-ui.exe"; Description: "Launch OryvexSNI"; Flags: nowait postinstall skipifsilent runascurrentuser

[UninstallRun]
Filename: "taskkill.exe"; Parameters: "/F /IM sni-spoof-rs-ui.exe /IM sni-spoof-rs.exe /IM xray.exe"; Flags: runhidden; RunOnceId: "KillOryvexSNIOnUninstall"

[Code]
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  ResultCode: Integer;
begin
  // Stop any running app or core processes so in-place upgrades overwrite files cleanly
  // without requiring the user to uninstall the previous version.
  Exec(ExpandConstant('{sys}\taskkill.exe'), '/F /IM sni-spoof-rs-ui.exe /IM sni-spoof-rs.exe /IM xray.exe', '', SW_HIDE, ewWaitUntilTerminated, ResultCode);
  Sleep(400);
  Result := '';
end;
