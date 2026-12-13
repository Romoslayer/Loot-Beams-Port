# Runs the automated visual test (src/visualtest) for one target on an invisible Windows desktop, so the game window
# never appears on the user's screen, never takes focus and never grabs the mouse. Gradle runs with --no-daemon so the
# game it launches is a child process and inherits the invisible desktop; low priority and 2 workers keep the PC usable.
#
#   powershell -ExecutionPolicy Bypass -File tools/testing/visual-test.ps1 -Target 26.4-neoforge
#
# Screenshots and <target>_results.txt land in versions/<target>/build/visualtest/; the Gradle log in build/visualtest-<target>.log.
param(
    [Parameter(Mandatory = $true)][string]$Target,
    [int]$TimeoutSeconds = 900
)
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$out = Join-Path $root "versions\$Target\build\visualtest"
$log = Join-Path $root "build\visualtest-$Target.log"
New-Item -ItemType Directory -Force (Join-Path $root 'build') | Out-Null
if (Test-Path $out) { Remove-Item -Recurse -Force $out }

$gradle = "`"$root\gradlew.bat`" --no-daemon :${Target}:runClient -PvisualTest --priority low --max-workers=2 -Dorg.gradle.parallel=false --console=plain"
$command = "cmd.exe /c `"$gradle > `"$log`" 2>&1`""
& (Join-Path $PSScriptRoot 'run-on-hidden-desktop.ps1') -CommandLine $command -WorkingDirectory $root -TimeoutSeconds $TimeoutSeconds
$code = $LASTEXITCODE

$results = Get-ChildItem -Path $out -Filter '*_results.txt' -ErrorAction SilentlyContinue
if ($results) { Get-Content $results.FullName } else { Write-Output "No results file; see $log" }
Get-ChildItem -Path (Join-Path $out 'screenshots') -Filter '*.png' -ErrorAction SilentlyContinue | ForEach-Object { Write-Output "screenshot: $($_.FullName)" }
exit $code
