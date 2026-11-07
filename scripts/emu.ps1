# Runs the Pleos Connect emulator outside Android Studio (Windows).
param(
    [Parameter(Position = 0)]
    [ValidateSet('start', 'wait', 'stop', 'status', 'console', 'launch')]
    [string]$Command
)

$Sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME }
       elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT }
       else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$Emulator = Join-Path $Sdk 'emulator\emulator.exe'
$Adb = Join-Path $Sdk 'platform-tools\adb.exe'
$Log = Join-Path $env:TEMP 'pleos-emulator.log'
$ConsolePort = if ($env:PLEOS_CONSOLE_PORT) { $env:PLEOS_CONSOLE_PORT } else { '8282' }
$Gpu = if ($env:PLEOS_GPU) { $env:PLEOS_GPU } else { 'host' }

function Get-PleosAvd {
    if ($env:PLEOS_AVD) { return $env:PLEOS_AVD }
    $avd = & $Emulator -list-avds | Where-Object { $_ -match 'pleos' } | Select-Object -First 1
    if (-not $avd) {
        Write-Host 'No Pleos AVD found. Create one in Android Studio or set PLEOS_AVD.'
        exit 1
    }
    return $avd
}

switch ($Command) {
    'start' {
        if ((& $Adb devices) -match '^emulator-') { Write-Host 'Emulator already running.'; break }
        $avd = Get-PleosAvd
        # -no-snapshot: always cold boot (required for VHAL) and never write a RAM snapshot to disk
        $proc = Start-Process -FilePath $Emulator -PassThru -NoNewWindow `
            -ArgumentList '-avd', $avd, '-no-snapshot', '-no-boot-anim', '-gpu', $Gpu `
            -RedirectStandardOutput $Log -RedirectStandardError "$Log.err"
        Write-Host "Started $avd (pid $($proc.Id)). Log: $Log"
    }
    'wait' {
        & $Adb wait-for-device
        while ((((& $Adb shell getprop sys.boot_completed) -join '').Trim()) -ne '1') { Start-Sleep -Seconds 2 }
        Write-Host 'Boot completed.'
    }
    'stop' {
        if ((& $Adb devices) -match '^emulator-') { & $Adb emu kill } else { Write-Host 'No emulator running.' }
    }
    'status' { & $Adb devices -l }
    'console' {
        # The Virtual Console listens on 8088 inside the guest; only the host side is configurable.
        & $Adb forward "tcp:$ConsolePort" tcp:8088 | Out-Null
        $url = "http://127.0.0.1:$ConsolePort"
        Write-Host "Virtual Console: $url"
        Start-Process $url
    }
    'launch' { & $Adb shell am start -n io.github.rulecade/.MainActivity }
    default {
        Write-Host 'usage: scripts\emu.cmd {start|wait|stop|status|console|launch}'
        exit 1
    }
}
