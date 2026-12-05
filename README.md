# Спортивный турнир ЛР6: HTTPS

Сервис работает по HTTPS на порту **8443**: https://localhost:8443

## Цепочка сертификатов

```
RBPO Root CA                     (выдан, course-root-ca.crt)
└── RBPO Issuing CA              (выдан, alias courseca)
    └── 1234567 Student CA       (мой промежуточный CA, pathlen:0)
        └── localhost            (мой серверный сертификат, SAN: localhost, 127.0.0.1)
```

- Номер студенческого билета: 1BIB23217 (указан в имени промежуточного CA и в OU серверного сертификата).
- Промежуточный CA подписан ключом `courseca` из хранилища `course-issuing-ca.p12`.
- Серверный сертификат подписан моим промежуточным CA (`ca:false`, `serverAuth`).
- Сертификаты выпущены утилитой `keytool` (JDK), хранилища в формате PKCS12.
- Рабочие файлы лежат в папке `certs/`: `my-ca.p12`, `server.p12`, `*.csr`, `*.crt`.
- Срок действия: мой CA до 14.01.2027, сервер до 04.01.2027 (выданный корень действует до 19.01.2027).

## Настройка Spring Boot

Файл `server.p12` лежит в `src/main/resources/`. В `application.properties` добавлено:

```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=classpath:server.p12
server.ssl.key-store-type=PKCS12
server.ssl.key-store-password=serverTlsPass
server.ssl.key-alias=server
```

## Доверие к корню

Корневой сертификат `certs/course-root-ca.crt` добавлен в «Доверенные корневые центры
сертификации» Windows (`certmgr.msc` → Импорт). Отпечаток SHA-1: AD:65:AE:C2:4C:CF:C1:80:9C:1D:55:30:E8:36:7C:E9:D2:1C:AF:BB.
После этого браузер открывает https://localhost:8443 без предупреждений.
В Postman для проверки добавлен тот же корень (Settings → Certificates → CA Certificates).