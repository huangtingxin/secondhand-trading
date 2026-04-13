# 释放8080端口
$processes = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($processes) {
    foreach ($p in $processes) {
        Stop-Process -Id $p.OwningProcess -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 2
    Write-Host "Port 8080 released"
} else {
    Write-Host "Port 8080 is free"
}

# 启动后端
Set-Location "E:\software\project-java\secondhand-trading"
Write-Host "Starting backend..."
Start-Process powershell -ArgumentList "-NoExit", "-Command", "mvn spring-boot:run" -WorkingDirectory "E:\software\project-java\secondhand-trading"
