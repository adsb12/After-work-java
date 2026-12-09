# 퇴근 토끼 · Java

Java Swing으로 만든 퇴근 카운트다운 위젯입니다. 도트 토끼는 평소에 눈을 깜빡이고, 퇴근 10분 전에는 두 번 뛰며, 퇴근할 때는 가방을 들고 걸어 나갑니다.

## 실행

- **Windows 64비트** — [Releases](../../releases/latest)에서 Windows ZIP을 받아 전체 압축을 푼 뒤, 폴더 안의 `AfterWorkBunny.exe`를 실행합니다. Java 런타임이 ZIP에 포함됩니다.
- **Java 21 이상이 설치된 경우** — [AfterWorkBunny.jar](../raw/refs/heads/main/dist/AfterWorkBunny.jar)를 다운로드하고 `java -jar AfterWorkBunny.jar`로 실행합니다.

우클릭 메뉴에서 퇴근 시간을 바꾸거나 애니메이션을 미리 볼 수 있습니다. 기본값은 18:00입니다. 마우스 왼쪽 버튼으로 위젯을 다른 모니터에 끌어다 놓을 수 있으며, 설정과 마지막 위치는 다시 실행할 때 복원됩니다.

## 소스 빌드

Java 21 JDK에서 다음 명령을 실행합니다.

```sh
mkdir -p build/classes
javac --release 21 -encoding UTF-8 -d build/classes src/AfterWorkBunny.java
jar --create --file build/AfterWorkBunny.jar --main-class AfterWorkBunny -C build/classes .
java -jar build/AfterWorkBunny.jar
```
