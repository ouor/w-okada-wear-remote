<p align="center">
  <img src="docs/logo.png" alt="w-okada Wear Remote" width="460" />
</p>

<p align="center">
  <a href="README.md">English</a> | <b>한국어</b>
</p>

<p align="center">
  <img src="docs/framed.png" alt="Galaxy Watch에서 실행 중인 앱" width="300" />
</p>

<p align="center">
  손목에서 목소리를 바꾸세요 —
  <a href="https://github.com/w-okada/voice-changer">w-okada Voice Changer</a>용 Wear OS 리모컨.
</p>

> 비공식 커뮤니티 도구입니다. w-okada Voice Changer 프로젝트와 직접적인 관련은 없습니다.

## 이럴 때 필요해요

PC에서 실시간 음성변환을 쓰는데, 손(또는 눈)이 키보드에 없을 때:

- **VRChat에서 헤드셋을 쓴 채로** — 화면도 안 보이고 마우스도 못 잡지만, 캐릭터(목소리)를 바꾸거나 잠깐 원래 목소리로 돌아가고 싶을 때. 손목만 까딱하면 됩니다.
- **방송·녹음 중** — 장면 사이에 목소리를 바꾸거나, 잠깐 변환을 꺼서 본 목소리로 말할 때. 게임이나 캡처에서 alt-tab 할 필요 없이.
- **마이크가 멀리 세팅돼 있을 때** — w-okada 돌아가는 PC는 팔이 안 닿아도, 워치는 손목에 있으니까.

## 무엇을 할 수 있나요

- **목소리 바꾸기** — 베젤을 돌려 모델 목록을 넘기고 탭하면 적용. 모델의 아바타와 이름이 워치에 바로 보입니다.
- **변환 즉시 ON/OFF** — 3연속 탭으로 변환된 목소리와 원래 목소리를 전환.
- **음정은 한 번만 설정** — 모델을 바꿔도 그대로 유지됩니다.
- **상태를 한눈에** — 연결 신호등, 변환 신호등, 현재 모델, 적용 여부.
- **항상 동기화** — PC에서 바꾼 것도 워치가 따라옵니다.
- **화면 켜둠** — 충전 중이거나 사용 중일 때 꺼지지 않습니다.
- **한국어 & 영어** — 워치 언어를 따릅니다.

| 제스처 | 동작 |
| --- | --- |
| 베젤 회전 | 모델 탐색(칸마다 햅틱) |
| 탭 | 선택한 모델 적용 |
| 3연속 탭 | 변환 ON / OFF |
| 길게 누르기(5초) | 설정 열기 |

## 필요한 것

- **Wear OS** 워치 (**Galaxy Watch6**, Wear OS 6에서 제작·테스트).
- 워치와 **같은 Wi-Fi**에 있는, **w-okada Voice Changer**가 돌아가는 PC.
- w-okada 서버가 로컬 네트워크에서 접근 가능해야 함 — 즉 `0.0.0.0`에 바인딩(보통 기본 설정), 기본 포트 `18888`.

## 설정하기

1. PC에서 **w-okada를 실행**하고 PC의 **LAN IP**(와 포트, 기본 `18888`)를 확인합니다.
2. **앱을 워치에 설치**합니다(무선 디버깅으로 연결) — 둘 중 하나:
   - [최신 릴리스](https://github.com/ouor/w-okada-wear-remote/releases/latest)에서 APK를 받아 `adb install w-okada-remote-<버전>-armeabi-v7a.apk`, **또는**
   - 소스에서 빌드: `./gradlew installDebug` (또는 Android Studio에서 프로젝트를 열어 워치에서 실행).
3. 워치에서 **5초 길게 누르기 → 설정**으로 들어가 PC의 **IP·포트**를 입력하고 **연결 테스트** 후 **저장**.
4. 끝 — **베젤을 돌려** 탐색하고 **탭해서** 적용하세요.

<p align="center">
  <img src="docs/settings.png" alt="설정 화면 — 서버 IP와 포트" width="240" />
</p>

## 알아두면 좋은 점

- **로컬 네트워크에서만** 동작합니다 — 계정도, 클라우드도 없이 워치가 w-okada에 직접 통신합니다.
- 통신은 LAN에서의 평문 **HTTP**입니다(w-okada 자체에 로그인이 없음). 신뢰하는 네트워크에서만 쓰세요.
- 이 워치에서는 앱의 흐릿한 **상시표시(앰비언트)** 가 지원되지 않아, 대신 **충전 중·사용 세션 동안 화면을 켜두는** 방식을 씁니다.

## 기술 사항

- **Kotlin**, **OkHttp**, 전통적 View 기반 UI(Compose 미사용).
- w-okada 내장 **REST API**로 제어 — `GET /info`, `POST /update_settings`(`modelSlotIndex` / `passThrough` / `tran`), 모델 아이콘 `GET /model_dir/{slot}/{iconFile}`.
- 계층 구조: 로직은 `input → RemoteController → VcGateway`, UI는 `MainRenderer`, 전력은 `KeepAwake`, 배선은 작은 `ServiceLocator`.
- 타깃: **Galaxy Watch6 (SM-R945N)**, Wear OS 6 / Android 16 (API 36), `minSdk 28`.

## 라이선스

[MIT](LICENSE) © 2026 ouor
