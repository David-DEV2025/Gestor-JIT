#define MyAppName "Gestor JIT"
#define MyAppVersion "1.0.0"
#define MyAppPublisher "Gestor JIT"
#define MyAppExeName "Gestor JIT.exe"
#define MyAppIcon "C:\Users\David Freitas\Documents\Gestor JIT\src\main\resources\images\gestor_jit.ico"
#define MyAppImage "C:\Users\David Freitas\Documents\Gestor JIT\build\jpackage\Gestor JIT"

[Setup]
AppId={{9A3A19B8-7D9D-4F2B-8D2E-6F7E5D2E1A9A}}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
UninstallDisplayIcon={app}\{#MyAppExeName}
WizardImageFile=C:\Users\David Freitas\Documents\Gestor JIT\src\main\resources\images\logo.JIT.png
WizardSmallImageFile=C:\Users\David Freitas\Documents\Gestor JIT\src\main\resources\images\logo.JIT.png
WizardImageStretch=yes
WizardKeepAspectRatio=yes
WizardSizePercent=100,100
DirExistsWarning=no
DefaultDirName={localappdata}\Programs\Gestor JIT
DefaultGroupName=Gestor JIT
DisableDirPage=no
DisableProgramGroupPage=no
PrivilegesRequired=lowest
ArchitecturesInstallIn64BitMode=x64compatible
Compression=lzma
SolidCompression=yes
SetupIconFile={#MyAppIcon}
WizardStyle=modern
AllowNoIcons=no
OutputDir=C:\Users\David Freitas\Documents\Gestor JIT\build\installer
OutputBaseFilename=GestorJIT-{#MyAppVersion}-Setup

[Languages]
Name: "brazilianportuguese"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Tasks]
Name: "desktopicon"; Description: "Criar atalho na área de trabalho"; GroupDescription: "Atalhos:"; Flags: unchecked

[Files]
Source: "{#MyAppImage}\*"; DestDir: "{app}"; Flags: recursesubdirs createallsubdirs ignoreversion
Source: ".\\Gestor JIT.cfg"; DestDir: "{app}\\app"; Flags: ignoreversion

[Icons]
Name: "{group}\Gestor JIT"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"
Name: "{userdesktop}\Gestor JIT"; Filename: "{app}\{#MyAppExeName}"; WorkingDir: "{app}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "Executar Gestor JIT"; Flags: nowait postinstall skipifsilent

[Code]
var DeleteUserData: Boolean;

function InitializeUninstall(): Boolean;
var ShouldDelete: Integer;
begin
  Result := True;
  DeleteUserData := False;
  ShouldDelete := MsgBox('Deseja remover dados do usuário do Gestor JIT (cache, logs, banco)?' + #13#10 +
    'Isto irá apagar as pastas:' + #13#10 +
    ExpandConstant('{userappdata}\GestorJIT') + #13#10 +
    ExpandConstant('{localappdata}\GestorJIT'),
    mbConfirmation, MB_YESNO);
  if ShouldDelete = IDYES then
    DeleteUserData := True;
end;

procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
begin
  if (CurUninstallStep = usPostUninstall) and DeleteUserData then
  begin
    if DirExists(ExpandConstant('{userappdata}\GestorJIT')) then
      DelTree(ExpandConstant('{userappdata}\GestorJIT'), True, True, True);
    if DirExists(ExpandConstant('{localappdata}\GestorJIT')) then
      DelTree(ExpandConstant('{localappdata}\GestorJIT'), True, True, True);
    if DirExists(ExpandConstant('{app}')) then
      DelTree(ExpandConstant('{app}'), True, True, True);
  end;
end;
