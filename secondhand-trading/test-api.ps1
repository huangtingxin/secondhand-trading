# 测试接口
Write-Host "Testing API..." -ForegroundColor Green
try {
    $response = Invoke-RestMethod -Uri "http://192.168.2.219:8081/api/product/list?pageNum=1&pageSize=10" -Method Get
    Write-Host "Response: $($response | ConvertTo-Json -Depth 10)" -ForegroundColor Cyan
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
    Write-Host "Check if backend is running on port 8081" -ForegroundColor Yellow
}
