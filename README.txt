1. Мод: залей всю папку в репозиторий GitHub (вместе с .github). Во вкладке Actions скачай артефакт lumen: внутри lumen-1.0.0.jar.
   Или локально: JDK 21 + Gradle 8.14, в папке mod команда gradle build.
2. Свой значок: замени mod/src/main/resources/assets/lumen/icon.png (64x64) и site/icon.png.
3. Лаунчер: положи jar рядом с lumen_launcher.py и запусти.
   EXE: pip install pyinstaller, затем pyinstaller --onefile --noconsole lumen_launcher.py (jar положи рядом с exe).
4. Сайт: положи jar в папку site и залей её на GitHub Pages или Netlify.
