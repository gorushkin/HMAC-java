# Сервис HMAC-SHA256

HTTP-сервис подписывает сообщения и проверяет их целостность с помощью общего секрета.

## Требования и запуск

Нужны JDK 21 и JAR-файлы из папки `lib/`. Сборка и запуск из корня проекта:

```sh
mkdir -p out/production
javac -cp 'lib/*' -d out/production $(find src -name '*.java')
java -cp 'out/production:lib/*' ru.yandex.practicum.ServerHMAC
```

Сервер читает `config.json` из текущей папки и слушает порт `listenPort`.

## Конфигурация

Формат `config.json`:

```json
{
  "hmacAlg": "SHA256",
  "secret": "<секрет-в-base64>",
  "listenPort": 8080,
  "maxMsgSizeBytes": 1048576
}
```

## API

Запросы и ответы имеют формат JSON в UTF-8. Подпись кодируется в base64url без `=`.

Подписать сообщение:

```sh
curl -sS -X POST http://localhost:8080/sign \
  -H 'Content-Type: application/json' \
  -d '{"msg":"hello"}'
```

Ответ: `{"signature":"<подпись>"}`.

Проверить подпись, подставив значение из ответа `/sign`:

```sh
curl -sS -X POST http://localhost:8080/verify \
  -H 'Content-Type: application/json' \
  -d '{"msg":"hello","signature":"<подпись>"}'
```

Ответ: `{"ok":true}` или `{"ok":false}`. Ошибки возвращаются в виде `{"error":"<код>"}`.

## Тесты

Тесты находятся в `test/`. Их можно запустить в IntelliJ IDEA с JDK 21, добавив JAR-файлы из `lib/` в зависимости проекта.