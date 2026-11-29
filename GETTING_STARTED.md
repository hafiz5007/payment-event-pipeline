# Getting Started — First-Time Setup

**Run these steps ONCE after cloning or when setting up Phase 0.**

---

## 1. Generate the Gradle Wrapper

The wrapper files (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`) are not checked in yet. Pick ONE option:

### Option A — Open in IntelliJ IDEA (easiest)
1. Open IntelliJ → **File → Open → select** `D:\GithubPublic2026\payment-event-pipeline`
2. IntelliJ detects it's a Gradle project → click **"Load Gradle Project"**
3. IntelliJ auto-generates the wrapper
4. Wait for "Gradle sync finished" at the bottom

### Option B — Command line (requires Gradle installed globally)
```powershell
# Windows PowerShell
gradle wrapper --gradle-version=8.11
```
```bash
# macOS / Linux
gradle wrapper --gradle-version=8.11
```

This creates `gradlew`, `gradlew.bat`, and `gradle/wrapper/` folder.

### Option C — Download a seed wrapper
If you don't have Gradle installed, copy the wrapper files from another working Gradle project (e.g. your `kotlin-katas` repo):
```powershell
Copy-Item D:\GithubPublic2026\kotlin-katas\gradlew .
Copy-Item D:\GithubPublic2026\kotlin-katas\gradlew.bat .
Copy-Item -Recurse D:\GithubPublic2026\kotlin-katas\gradle .
```

---

## 2. Verify Build

Once the wrapper is in place:

```powershell
# Windows PowerShell
.\gradlew.bat build -x test
```
```bash
# macOS / Linux
./gradlew build -x test
```

Expected output: `BUILD SUCCESSFUL`

---

## 3. Start Local Kafka

```powershell
docker compose up -d
```

Verify:
```powershell
docker compose ps
```

You should see `payment-pipeline-kafka` with status `healthy` (after ~15 seconds).

Check Kafka is reachable:
```powershell
docker exec -it payment-pipeline-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```
(Empty output is fine — no topics created yet.)

---

## 4. Run the Spring Boot App

```powershell
.\gradlew.bat bootRun
```

Expected log output (last lines):
```
Started PaymentPipelineApplication in X.XXX seconds
Tomcat started on port 8080
```

### Verify

```powershell
curl http://localhost:8080/actuator/health
```

Expected: `{"status":"UP"}`

---

## 5. Stop everything

```powershell
# Stop app: Ctrl+C in the terminal running bootRun

# Stop Kafka
docker compose down
```

---

## ⚠ Common Issues

### "No main manifest attribute" or "no main method"
→ You're running the wrong task. Use `./gradlew bootRun`, NOT `java -jar`.

### "Could not connect to Kafka at localhost:9092"
→ Docker Kafka isn't running. Run `docker compose up -d` and wait 15 seconds.

### "Toolchain JVM 21 not available"
→ Gradle should auto-download. If stuck, install JDK 21 manually from https://adoptium.net and point `JAVA_HOME` at it.

### Test fails with "topic creation error"
→ Phase 0 tests don't need Kafka. If a test still tries to connect, that's a Phase 4 Testcontainers setup task.

---

## ✅ Phase 0 Success Criteria

- [ ] Gradle wrapper generated
- [ ] `./gradlew build -x test` → BUILD SUCCESSFUL
- [ ] `docker compose up -d` → Kafka container healthy
- [ ] `./gradlew bootRun` → app starts, `/actuator/health` returns UP
- [ ] IntelliJ can open the project and resolve all dependencies

**Once all 5 ticked → Phase 0 is done. Move to Phase 1.**

---

*Last updated: 29 Nov 2026*
