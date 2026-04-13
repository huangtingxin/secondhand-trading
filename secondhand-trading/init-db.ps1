# 初始化测试数据脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  初始化测试数据" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 常见的MySQL安装路径
$mysqlPaths = @(
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe",
    "C:\xampp\mysql\bin\mysql.exe",
    "C:\wamp\bin\mysql\mysql8.0.27\bin\mysql.exe"
)

$mysqlExe = $null
foreach ($path in $mysqlPaths) {
    if (Test-Path $path) {
        $mysqlExe = $path
        Write-Host "找到MySQL: $path" -ForegroundColor Green
        break
    }
}

if (-not $mysqlExe) {
    # 尝试从PATH中查找
    $mysqlExe = Get-Command mysql -ErrorAction SilentlyContinue
    if ($mysqlExe) {
        $mysqlExe = $mysqlExe.Source
        Write-Host "找到MySQL: $mysqlExe" -ForegroundColor Green
    }
}

if (-not $mysqlExe) {
    Write-Host "错误: 未找到MySQL命令行工具!" -ForegroundColor Red
    Write-Host ""
    Write-Host "请手动执行以下步骤:" -ForegroundColor Yellow
    Write-Host "1. 打开Navicat或MySQL Workbench" -ForegroundColor White
    Write-Host "2. 连接到本地MySQL (root/root)" -ForegroundColor White
    Write-Host "3. 执行文件: init-test-data.sql" -ForegroundColor White
    Write-Host ""
    pause
    exit
}

Write-Host ""
Write-Host "正在执行SQL脚本..." -ForegroundColor Green

$sqlFile = ".\init-test-data.sql"
if (Test-Path $sqlFile) {
    $content = Get-Content $sqlFile -Raw
    
    try {
        $process = Start-Process -FilePath $mysqlExe `
            -ArgumentList "-u root -proot" `
            -RedirectStandardInput $sqlFile `
            -NoNewWindow `
            -Wait `
            -PassThru
        
        if ($process.ExitCode -eq 0) {
            Write-Host ""
            Write-Host "✓ 测试数据初始化成功!" -ForegroundColor Green
            Write-Host ""
            Write-Host "已创建3个测试用户:" -ForegroundColor Cyan
            Write-Host "  用户ID 1: 测试用户1 (13800138000)" -ForegroundColor White
            Write-Host "  用户ID 2: 测试用户2 (13800138001)" -ForegroundColor White
            Write-Host "  用户ID 3: 张三 (13800138002)" -ForegroundColor White
            Write-Host ""
            Write-Host "现在可以运行 quick-login-test.ps1 进行登录测试" -ForegroundColor Yellow
        } else {
            Write-Host ""
            Write-Host "✗ SQL执行失败,退出码: $($process.ExitCode)" -ForegroundColor Red
        }
    } catch {
        Write-Host ""
        Write-Host "✗ 执行出错: $($_.Exception.Message)" -ForegroundColor Red
        Write-Host ""
        Write-Host "请手动在Navicat中执行 init-test-data.sql 文件" -ForegroundColor Yellow
    }
} else {
    Write-Host "错误: 找不到SQL文件 $sqlFile" -ForegroundColor Red
}

Write-Host ""
pause
