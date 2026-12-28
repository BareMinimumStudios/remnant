param(
    [ValidateSet('1.20.1','1.21.1','26.3','26.4','26.4.1','all')]
    [string]$Minecraft = '1.21.1',
    [switch]$Clean
)
$arguments = @('--minecraft', $Minecraft)
if ($Clean) { $arguments += 'clean' }
python "$PSScriptRoot/prepare_release.py" @arguments
if ($LASTEXITCODE) { throw 'Build or verification failed.' }
