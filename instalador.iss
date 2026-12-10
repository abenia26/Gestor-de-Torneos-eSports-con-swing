; Script de Inno Setup para TourneyManager 1.0.0
; Empaqueta la imagen de aplicación que crea jpackage (dist\jpackage\TourneyManager)
; Se compila con "Run Target > instalador" en NetBeans o con:  ISCC.exe instalador.iss

#define MyAppName "TourneyManager"
#define MyAppVersion "1.0.0"
#define MyAppPublisher "Héctor Abenia y Sergio Sarasa"
#define MyAppExeName "TourneyManager.exe"

[Setup]
; AppId identifica la aplicación en Windows (no cambiarlo entre versiones)
AppId={{6F1E2B7C-3A4D-4E8F-9B21-7C5D3E9A1F42}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppVerName={#MyAppName} {#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
OutputDir=dist
OutputBaseFilename={#MyAppName}-{#MyAppVersion}-setup
SetupIconFile=recursos\icono.ico
UninstallDisplayIcon={app}\{#MyAppExeName}
UninstallDisplayName={#MyAppName} {#MyAppVersion}
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
; Todo el contenido de la app-image: TourneyManager.exe, app\ (jar y .cfg) y runtime\ (JRE)
Source: "dist\jpackage\{#MyAppName}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"
Name: "{group}\Desinstalar {#MyAppName}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExeName}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "{cm:LaunchProgram,{#MyAppName}}"; Flags: nowait postinstall skipifsilent
