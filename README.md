REST-сервис для внутренних переводов между счетами и получения выписок.


### Требования
- Docker и Docker Compose
- Java 17 (для локальной сборки)

### Запуск одной командой

```bash
# Клонировать репозиторий
https://github.com/azhumabekov/test1.git
cd test1

# Собрать проект
./gradlew clean bootJar

# Запустить через Docker Compose
docker-compose up --build
