# 퇴근 토끼 · Java

Java Swing으로 만든 바탕화면 위젯입니다. 도트 토끼와 함께 퇴근까지 남은 시간을 확인할 수 있습니다.

## 주요 기능

- **퇴근 카운트다운** — 기본 퇴근 시간은 18:00이며, 위젯을 우클릭해 바꿀 수 있습니다.
- **도트 애니메이션** — 토끼가 평소에는 눈을 깜빡이고, 퇴근 10분 전에는 두 번 뛰며, 퇴근 시간이 되면 가방을 들고 걸어 나갑니다. 우클릭 메뉴에서 미리 볼 수 있습니다.
- **위치 기억** — 위젯을 드래그해 다른 모니터로 옮길 수 있고, 다시 열면 마지막 위치와 설정을 복원합니다.

## 다운로드 및 실행

- **Windows 64비트** — [Releases](../../releases/latest)에서 Windows ZIP을 받아 전체 압축을 푼 뒤, 폴더 안의 `AfterWorkBunny.exe`를 실행합니다. Java 런타임이 ZIP에 포함됩니다.
- **Java 21 이상이 설치된 경우** — [AfterWorkBunny.jar](../raw/refs/heads/main/dist/AfterWorkBunny.jar)를 다운로드하고 `java -jar AfterWorkBunny.jar`로 실행합니다.

## 소스 빌드

Java 21 JDK에서 다음 명령을 실행합니다.

```sh
mkdir -p build/classes
javac --release 21 -encoding UTF-8 -d build/classes src/AfterWorkBunny.java
jar --create --file build/AfterWorkBunny.jar --main-class AfterWorkBunny -C build/classes .
java -jar build/AfterWorkBunny.jar
```
