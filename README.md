# portfolio-backend
- Kod się zmienił: docker compose up -d --build
- Nic się nie zmieniło, chcesz tylko włączyć: docker compose up -d

W Gicie plik mvnw ma tryb 100644, czyli zwykły plik. Na Windowsie to nie ma znaczenia, ale na Linuxie w GitHub Actions ./mvnw zakończy się błędem Permission denied. Pliki wykonywalne mają w Gicie tryb 100755.
PS C:\Users\ewus9\IdeaProjects\PORTFOLIO\portfolio_backend> git update-index --chmod=+x mvnw
PS C:\Users\ewus9\IdeaProjects\PORTFOLIO\portfolio_backend> git ls-files -s mvnw
100755 bd8896bf2217b46faa0291585e01ac1a3441a958 0       mvnw

.\mvnw.cmd -B -ntp verify