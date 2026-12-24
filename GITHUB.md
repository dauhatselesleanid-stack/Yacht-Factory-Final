# Публикация проекта на GitHub

В архиве подготовлены `.gitignore` и GitHub Actions workflow `.github/workflows/maven.yml`. Workflow запускает `mvn clean verify` при push и pull request в ветки `main` и `master`.

Для публикации из папки проекта выполните:

```bash
git status
git add .
git commit -m "Complete YachtFactory laboratory project"
git push -u origin main
```

Если локальная ветка называется `master`, используйте:

```bash
git push -u origin master
```

Если remote ещё не настроен:

```bash
git remote add origin https://github.com/dauhatselesleanid-stack/Yacht-Factory.git
git push -u origin main
```

После push откройте вкладку **Actions** репозитория и проверьте выполнение Maven workflow. Пароль приложения, зашифрованные пользовательские файлы и папка `target` исключены из Git через `.gitignore`.

Публикация из этой среды не выполнялась: для push требуется авторизация владельца репозитория на GitHub.
