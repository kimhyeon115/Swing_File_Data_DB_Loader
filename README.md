# 공공기관 계측 데이터 수집 및 실시간 업로드 시스템 (DataUpload_Jeungpyeong)

이 프로젝트는 공공기관(지자체 현장 계측 PC)에서 로컬 텍스트 파일(TXT/CSV) 형태로 생성되는 대용량 IoT 센서 계측 데이터를 실시간 감지하여, 중앙 관계형 데이터베이스(MariaDB)로 안정적으로 정제 및 파싱하여 일괄 업로드(Batch Insert)하는 **자바 기반의 실시간 수집 에이전트 프로그램**입니다.

실무 프로젝트의 소스코드 구조를 유지하면서, **자원 최적화(Try-With-Resources)**, **메모리 할당 효율화(Collections.emptyList())**, **성능 튜닝(StringBuilder)** 기법을 실제 운영 코드에 직접 적용 및 개선하여 코드의 가동성(Stability)과 리소스 효율성을 보장했습니다.

---

## 🛠️ 기술 스택 및 아키텍처
* **Language/Platform**: Java SE (JDK 17)
* **Library/Framework**: HikariCP (Connection Pool), MariaDB JDBC Driver
* **UI**: Java Swing (GUI 모니터링 화면)
* **Database**: MariaDB

### 📐 핵심 아키텍처 흐름
```mermaid
graph TD
    A[로컬 계측 TXT 파일] -->|NIO FileChannel & Offset Tailing| B(FileService)
    B -->|신규 데이터 검출| C(ParseService)
    C -->|도메인 파싱 및 데이터 레코드화| D(InsertService)
    D -->|HikariCP Connection Pool| E(DataRepository)
    E -->|Batch Insert 실행| F[(MariaDB)]
    G[DataScheduler] -->|정기적 스케줄링 실행| B
```

---

## 🚀 적용된 주요 성능 최적화 및 안정성 개선

### 1) DB 커서 누수 방지 (Try-With-Resources 중첩 적용)
* **위치**: `repository.LoggerRepository.findSensors()`
* **내용**: 기존 JDBC 코드에서는 `Connection`과 `PreparedStatement`만 자동으로 닫히고, 실제 쿼리 실행 결과인 `ResultSet`은 닫히지 않고 방치되어 데이터베이스 내 **커서 누수(Cursor Leak)** 및 커넥션 풀 고갈 장애 위험이 있었습니다.
* **개선**: `ResultSet`을 획득하는 구문을 **중첩 `try-with-resources` 블록**으로 완전히 감싸 예외 발생 여부와 상관없이 무조건 클로즈되도록 보장했습니다.
```java
try (Connection conn = DBConfig.getDataSource().getConnection();
     PreparedStatement ps = conn.prepareStatement(Q_SENSOR)) {
    ps.setInt(1, loggerId);
    try (ResultSet rs = ps.executeQuery()) {
        // Safe Processing...
    }
}
```

### 2) 불필요한 힙 객체 할당 최적화 (Collections.emptyList)
* **위치**: `repository.LoggerRepository`, `service.ParseService`
* **내용**: 조회 결과가 없거나 예외(Exception)가 발생하는 상황에서 습관적으로 `new ArrayList<>()`를 새로 생성하여 리턴할 경우, 불필요한 빈 배열 객체가 JVM 힙 메모리를 점유하여 잦은 가비지 컬렉션(GC)을 유발하게 됩니다.
* **개선**: 값이 비어 있거나 예외가 발생한 예외 상황에서는 JVM 전역 싱글톤 인스턴스인 **`java.util.Collections.emptyList()`**를 반환하여 메모리 낭비를 방지했습니다.
```java
public List<Sensor> findSensors(int loggerId) {
    try {
        // ...
        return list;
    } catch (Exception e) {
        e.printStackTrace();
        return java.util.Collections.emptyList(); // 힙 메모리 추가 할당 0% 보장
    }
}
```

### 3) 문자열 누적 연산 성능 개선 (StringBuilder 요약 로그)
* **위치**: `scheduler.DataTask.run()`
* **내용**: 스케줄러 배치 구동 시 각 로거(Logger)별 처리 결과를 수집하여 최종 요약 로그(Batch Run Summary)를 콘솔 및 GUI 화면에 출력해야 합니다. 루프 내에서 String `+` 연산을 사용할 경우 무수한 String 인스턴스가 동적 생성되는 성능 병목이 생깁니다.
* **개선**: **`StringBuilder`** 가변 버퍼를 도입하여 루프 내부에서 하나의 스트링 빌더 공간 내에서만 연산이 일어나도록 최적화했습니다.
```java
StringBuilder runSummary = new StringBuilder("\n[배치 실행 요약]\n");
for (Logger logger : loggers) {
    // ...
    runSummary.append("- ").append(logger.getCode()).append(": ").append(records.size()).append("건 완료\n");
}
logService.log(runSummary.toString(), null, null, false);
```

### 4) 로거별 개별 장애 격리 (Fault Tolerance)
* **위치**: `scheduler.DataTask.run()`
* **내용**: 기존 레거시 코드에서는 여러 개의 수집 장비 파일 중 하나의 파일에 오류(예: 센서 정보 미매핑)가 발생하면 `return`문으로 프로세스를 즉각 탈출하여 다른 정상 장비의 수집까지 강제 정지되는 심각한 결함이 있었습니다.
* **개선**: 해당 블록을 `continue`로 변경하여 에러 장비는 요약문(`runSummary`)에 기록 및 안전하게 회전 처리하고, **나머지 정상 로거들의 수집은 중단 없이 정상적으로 계속 완수**되도록 고도화했습니다.

---

## 📂 프로젝트 폴더 구조
```text
DataUpload_Jeungpyeong/
│
├── src/
│   ├── app/
│   │   └── AppMain.java          # 프로그램 진입점 (Main)
│   ├── config/
│   │   └── DBConfig.java         # HikariCP DBCP 설정
│   ├── model/
│   │   ├── Logger.java           # 수집 대상 기기 엔티티
│   │   ├── Sensor.java           # 센서 엔티티
│   │   └── DataRecord.java       # 정제된 계측 레코드 DTO
│   ├── repository/
│   │   ├── LoggerRepository.java # 장비 정보 조회 (try-with-resources 최적화)
│   │   └── DataRepository.java   # MariaDB 대용량 Batch Insert 구현
│   ├── scheduler/
│   │   ├── DataScheduler.java    # 정기적 배치 구동 스케줄러
│   │   └── DataTask.java         # 스케줄 작업 실행 (StringBuilder 요약 로그 및 장애 격리)
│   ├── service/
│   │   ├── FileService.java      # NIO FileChannel & Offset 기반 파일 Tailing
│   │   ├── ParseService.java     # CSV 수치 파싱 및 정밀 수집 검증 (emptyList 최적화)
│   │   ├── LogService.java       # 화면 출력 및 에러 로깅
│   │   └── LogRotationService.java # 수집 완료 대용량 파일 백업 회전(Rotation)
│   └── ui/
│       └── MainFrame.java        # Swing 기반 실무 관제 UI
│
├── .gitignore
└── README.md
```

---

## 🏃‍♂️ 실행 및 동작 원리

이 에이전트는 로컬에 적재되는 대용량 계측 로그 파일의 마지막 읽은 포지션(Byte Offset)을 `common/offset/` 경로에 개별 텍스트 파일로 저장/관리합니다. 스케줄러 작동 시 이 오프셋을 로드하고, **NIO FileChannel**의 `position(offset)` 메서드를 활용해 파일의 끝부분에서 추가된 신규 텍스트만 O(1) 성능으로 정밀 감지하여 디스크 I/O 비용을 획기적으로 낮춥니다.
