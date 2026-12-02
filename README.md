# NanoGuard

512MB급 소형 서버 환경에서 장애를 탐지하고 자동 복구해 서비스 가용성을 유지하는 백엔드 운영 실험 프로젝트입니다.

## 김지원의 기여

- Spring Boot 앱과 MySQL, Nginx를 Docker Compose에 구성하고 Actuator가 노출하는 메트릭을 Prometheus가 수집하도록 연결했습니다. [메트릭 수집 설정](https://github.com/xixvivji/NanoGuard/blob/642ca87e96f53bf4aac4b3ebf07387b297cc3aca/infra/prometheus/prometheus.yml)
- Prometheus에서 15초마다 메트릭을 수집하도록 설정했습니다. HTTP 5xx 오류와 P95 응답 지연이 일정 시간 지속되면 Alertmanager로 알림을 보내도록 규칙을 작성했습니다. [알림 조건](https://github.com/xixvivji/NanoGuard/blob/642ca87e96f53bf4aac4b3ebf07387b297cc3aca/infra/prometheus/alerts.yml)

![메인 대시보드 UI 시안 · AI로 생성한 예시 데이터와 화면 구성](<docs/images/ui-concept.webp>)

*메인 대시보드 UI 시안 · AI로 생성한 예시 데이터와 화면 구성*

## 1. 프로젝트 목표

- 저사양 서버(0.5GB RAM + swap)에서 안정적인 서비스 운영
- 장애 탐지 -> 알림 -> 자동 복구 흐름 검증
- 운영 지표 기반으로 문제 원인 빠르게 파악

## 2. 핵심 기능

- Spring Boot API + Health Check (`/actuator/health`)
- Prometheus 메트릭 수집 (`/actuator/prometheus`)
- Grafana 대시보드 시각화
- Alertmanager 알림(Slack/Discord)
- 장애 주입(지연/에러/메모리/DB 지연) 테스트 엔드포인트
- 헬스체크 실패 시 자동 재시작(Docker restart policy)

## 3. 장애 시나리오

1. 5xx 급증 (Nginx 502 포함)
2. DB 응답 지연으로 인한 타임아웃 증가
3. 메모리 부족 상황에서 스왑 + 재시작 정책 검증

## 4. 기술 스택

- Backend: Java 17, Spring Boot
- Infra: Docker Compose, Nginx, MySQL
- Observability: Prometheus, Grafana, Alertmanager
- CI/CD: GitHub Actions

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

- HTTP 5xx 비율
- 응답 시간 p95
- JVM Heap 사용률
- 컨테이너 재시작 횟수
- DB 연결 지연

## 9. 기대 효과

- 저사양 서버에서도 장애 대응 체계 구축 가능
- 배포/운영 안정화 역량을 수치로 증명
- 실제 운영에 가까운 SRE 실전 경험 확보
