# create_shortcut.ps1
# «апускай этот файл из папки установки (файл должен быть выполнен как файл)

# получить папку скрипта (надЄжно)
$scriptFile = $MyInvocation.MyCommand.Definition
$installFolder = Split-Path -Parent $scriptFile

$target = Join-Path $installFolder 'TheWildTrail.exe'
$icon   = Join-Path $installFolder 'TheWildTrail.ico'
$desktop = [Environment]::GetFolderPath('Desktop')  # рабочий стол текущего пользовател€
$linkPath = Join-Path $desktop 'TheWildTrail.lnk'

# лог (по€снение что пошло не так)
$log = Join-Path $installFolder 'create_shortcut_log.txt'
"==== $(Get-Date) ====" | Out-File $log -Encoding utf8

"installFolder=$installFolder" | Out-File $log -Append
"target=$target" | Out-File $log -Append
"icon=$icon" | Out-File $log -Append
"linkPath=$linkPath" | Out-File $log -Append

if (-not (Test-Path $target)) {
    "ERROR: target not found" | Out-File $log -Append
} else {
    "Target exists" | Out-File $log -Append
}

if (-not (Test-Path $icon)) {
    "WARNING: icon not found (will try exe icon)" | Out-File $log -Append
}

# создать €рлык
$wsh = New-Object -ComObject WScript.Shell
$shortcut = $wsh.CreateShortcut($linkPath)
$shortcut.TargetPath = $target
$shortcut.WorkingDirectory = $installFolder
# если .ico есть Ч указать его, иначе вз€ть иконку из exe
if (Test-Path $icon) {
    $shortcut.IconLocation = "$icon,0"
} elseif (Test-Path $target) {
    $shortcut.IconLocation = "$target,0"
}
$shortcut.Save()

"Shortcut created" | Out-File $log -Append