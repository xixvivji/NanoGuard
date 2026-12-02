# NanoGuard

512MB급 소형 서버를 대상으로 Spring Boot 앱의 오류와 응답 지연을 관찰하고, 컨테이너 종료 후 재시작 동작을 실험하는 프로젝트입니다.

## 김지원의 기여

- Spring Boot와 MySQL 앞에 Nginx를 두고, Prometheus가 Actuator 메트릭을 15초마다 수집하도록 구성했습니다. [Compose 구성](docker-compose.yml) · [수집 설정](infra/prometheus/prometheus.yml)
- 간헐적인 오류와 지속적인 지연을 구분하기 위해 알림마다 기준과 지속 시간을 지정했습니다. Prometheus는 15초마다 아래 규칙을 평가해 Alertmanager로 전달합니다. [알림 규칙](infra/prometheus/alerts.yml)

| 알림 | 판단 기준 | 지속 시간 |
| --- | --- | --- |
| HTTP 5xx 증가 | 최근 5분간 애플리케이션에서 발생한 초당 5xx 응답 수가 0.2건 초과 | 2분 |
| P95 응답 지연 | 최근 5분간 HTTP 요청의 95번째 백분위 응답 시간이 1초 초과 | 3분 |

![메인 대시보드 UI 시안 · AI로 생성한 예시 데이터와 화면 구성](<docs/images/ui-concept.webp>)

*메인 대시보드 UI 시안 · AI로 생성한 예시 데이터와 화면 구성*

## 1. 프로젝트 목표

- 저사양 서버(0.5GB RAM + swap)에서 안정적인 서비스 운영
- 장애 탐지와 알림 흐름, 프로세스 종료 후 재시작 동작 검증
- 운영 지표 기반으로 문제 원인 빠르게 파악

## 2. 핵심 기능

- Spring Boot API + Health Check (`/actuator/health`)
- Prometheus 메트릭 수집 (`/actuator/prometheus`)
- Grafana 대시보드 시각화
- Alertmanager 웹훅 알림 ([수신 설정](infra/alertmanager/alertmanager.yml))
- 장애 주입(지연/에러/메모리/DB 지연) 테스트 엔드포인트
- 상태 확인: Docker가 앱의 `/actuator/health`와 MySQL의 응답을 검사합니다. 연속 실패는 `docker compose ps`에서 `unhealthy`로 표시됩니다.
- 재시작: 컨테이너의 주 프로세스가 예기치 않게 종료되면 Docker의 `restart: unless-stopped` 정책이 컨테이너를 다시 시작합니다. [Compose 설정](docker-compose.yml)

## 3. 장애 시나리오

1. 앱의 HTTP 5xx 발생률 상승
2. DB 응답 지연으로 인한 타임아웃 증가
3. 메모리 부족 상황에서 스왑 + 재시작 정책 검증

## 4. 기술 스택

- Backend: Java 17, Spring Boot
- Infra: Docker Compose, Nginx, MySQL
- Observability: Prometheus, Grafana, Alertmanager

## 5. 아키텍처

User -> Nginx -> Spring Boot -> MySQL  
-> Prometheus -> Grafana / Alertmanager

## 6. 실행 방법

```bash
docker compose up -d --build
```

```bash
curl http://localhost/api/ping
curl http://localhost/actuator/health
curl http://localhost:9090/-/ready
curl http://localhost:3000/api/health
```

## 7. 장애 주입 API (테스트용)

```bash
# API 지연 800ms
curl -X POST "http://localhost/api/chaos/latency?ms=800"

# API 에러율 30%
curl -X POST "http://localhost/api/chaos/error-rate?value=0.3"

# DB 지연 1500ms (SELECT SLEEP)
curl -X POST "http://localhost/api/chaos/db-delay?ms=1500"

# JVM 메모리 120MB 점유
curl -X POST "http://localhost/api/chaos/memory?mb=120"

# 장애 주입 초기화
curl -X POST "http://localhost/api/chaos/reset"
```

## 8. 운영 지표

- 초당 HTTP 5xx 응답 수
- 응답 시간 p95
- JVM Heap 사용률
- 컨테이너 재시작 횟수
- DB 연결 지연

## 9. 기대 효과

- 저사양 서버에서도 장애 대응 체계 구축 가능
- 배포/운영 안정화 역량을 수치로 증명
- 실제 운영에 가까운 SRE 실전 경험 확보
