# 색 규격

기준 시안 보드: "공통 · 색 규격". 코드: `shared/.../ui/TraceColors.kt`.

색은 PANTONE Light & Shadow 팔레트 8색과, 이 8색을 진하게 또는 옅게 만든 색만 쓴다. 흰 카드 `#FFFFFF`는 예외다. 화면 파일은 팔레트 이름이 아니라 쓰임별 이름을 쓴다.

## 팔레트

| 이름 | PANTONE | HEX | 쓰임 |
| --- | --- | --- | --- |
| Cloud Dancer | 11-4201 | `#F0EEE9` | 화면 바탕 |
| Veiled Vista | 12-6000 | `#C7E2C8` | 정답 면 |
| Baltic Sea | 14-4320 | `#79B5D8` | 주요 색의 기준, 그래프 |
| Golden Mist | 13-0624 | `#D5CD94` | 형광 밑줄, 하이라이트 |
| Quiet Violet | 16-3610 | `#A693AC` | 오답 계열의 기준 |
| Cloud Cover | 16-1523 | `#999393` | 선, 꺼진 아이콘 |
| Hematite | 17-5800 | `#756F6A` | 글자색의 기준 |
| Blue Fusion | 18-4218 | `#496275` | 진한 카드 |

## 쓰임별 색

| 분류 | 토큰 | HEX | 쓰는 곳 |
| --- | --- | --- | --- |
| 글자 | `textPrimary` | `#3D3936` | 본문, 제목, 선택된 탭 |
| | `textSecondary` | `#5F5A56` | 설명, 목록 보조 |
| | `textMuted` | `#6E6864` | 꺼진 탭, 메타 정보 |
| 바탕 | `background` | `#F0EEE9` | 화면 |
| | `card` | `#FFFFFF` | 카드, 시트, 탭 바 |
| | `note` / `noteLine` | `#FAF8F1` / `#E5E1D6` | 풀이 노트와 줄 |
| 선 | `border` | `#D6D2CC` | 카드, 입력칸 테두리 |
| | `divider` | `#E7E4DE` | 목록 사이, 탭 바 위 |
| 강조 | `primary` | `#2D6A8F` | 주요 버튼, 선택, 링크 (Baltic Sea를 진하게) |
| | `primaryDark` | `#245677` | 누른 상태 |
| | `primarySoft` | `#E3F0F7` | 선택된 칩, 안내 카드 |
| | `chart` | `#79B5D8` | 그래프, 홈 잔디 (Baltic Sea 그대로) |
| | `cardDark` | `#496275` | 진한 카드 (Blue Fusion) |
| | `highlight` | `#D5CD94` | 형광 밑줄 |
| 정답 | `correct` | `#3E6A4C` | 맞음 글자 |
| | `correctFill` | `#C7E2C8` | 맞음 큰 글자 면 |
| | `correctSoft` | `#E3EFE3` | 맞음 카드 |
| 오답 | `wrong` | `#6E5876` | 틀림 글자 |
| | `wrongFill` | `#D2CAD1` | 틀림 큰 글자 면 (Quiet Violet 40% + Cloud Dancer 60%) |
| | `wrongSoft` | `#EFEAF0` | 틀림 카드 |
| 주의 | `warning` | `#6E6128` | 마감, 남은 횟수 |
| | `warningSoft` | `#F3EFD6` | 주의 카드 |

## 대비 규칙

- 글자 토큰(`textPrimary`, `textSecondary`, `textMuted`, `primary`, `correct`, `wrong`, `warning`)은 `background`와 `card` 위에서 4.5 : 1 이상이다.
- 흰 글자는 `primary`(5.9 : 1), `primaryDark`, `cardDark`(6.4 : 1) 위에만 둔다.
- Baltic Sea, Golden Mist, Quiet Violet, Cloud Cover는 그대로 글자에 쓰지 않는다. Baltic Sea 위 흰 글자는 2.2 : 1이다.
- 로그인의 카카오 `#FEE500` / `#191919`, 애플 `#000000` 버튼은 각 회사 규정 색을 그대로 쓴다.
