# Windows - setup

1. Actions -> build-windows -> Run -> artifact klog-exe download, zip kholo.
2. config.example.json ko config.json bana ke token/bot_token/chat_id bharo.
3. klog.exe double-click. Ye khud ko %APPDATA%\KLogSvc\ me copy karta hai
   aur startup me register ho jata hai. config.json bhi wahan copy kar do.
4. Firewall prompt aaye to Allow.
5. Dashboard: http://localhost:8080/<token>
   Phone se: laptop ka IP (ipconfig) -> http://<ip>:8080/<token> (same Wi-Fi).

Defender flag kare to Windows Security > Exclusions me folder add karo.
Admin windows ki keys chahiye to ek baar "Run as administrator".