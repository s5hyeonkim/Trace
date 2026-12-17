# Trace — 색 (Light & Shadow)

화면 파일의 HEX는 `TraceColors`만 쓴다. 기준은 시안 "공통 · 색 규격" (#23).

## 팔레트

| 토큰 | 이름 | HEX |
| --- | --- | --- |
| `cloudDancer` | Cloud Dancer | `#F0EEE9` |
| `veiledVista` | Veiled Vista | `#C7E2C8` |
| `balticSea` | Baltic Sea | `#79B5D8` |
| `goldenMist` | Golden Mist | `#D5CD94` |
| `quietViolet` | Quiet Violet | `#A693AC` |
| `cloudCover` | Cloud Cover | `#999393` |
| `hematite` | Hematite | `#756F6A` |
| `blueFusion` | Blue Fusion | `#496275` |

## 쓰임

| 토큰 | HEX | 쓰임 |
| --- | --- | --- |
| `textPrimary` | `#3D3936` | 본문, 선택된 탭 |
| `textSecondary` | `#5F5A56` | 보조 글자 |
| `textMuted` | `#6E6864` | 선택 안 된 탭 |
| `background` | `#F0EEE9` | 화면 바탕 |
| `card` | `#FFFFFF` | 카드, 탭 바 |
| `note` | `#FAF8F1` | 노트 면 |
| `noteLine` | `#E5E1D6` | 노트 줄 |
| `border` | `#D6D2CC` | 카드 테두리 |
| `divider` | `#E7E4DE` | 탭 바 위 선 |
| `primary` | `#2D6A8F` | 버튼. Baltic Sea를 진하게 |
| `primaryDark` | `#245677` | 버튼의 어두운 자리 |
| `primarySoft` | `#E3F0F7` | 옅은 강조 |
| `chart` | `#79B5D8` | 차트 |
| `cardDark` | `#496275` | 어두운 카드 |
| `highlight` | `#D5CD94` | 드문 강조 |
| `correct` | `#3E6A4C` | 정답 글자 |
| `correctFill` | `#C7E2C8` | 정답 면 |
| `correctSoft` | `#E3EFE3` | 옅은 정답 면 |
| `wrong` | `#6E5876` | 오답 글자. 테마 `error` |
| `wrongFill` | `#D2CAD1` | 오답 면 |
| `wrongSoft` | `#EFEAF0` | 옅은 오답 면 |
| `warning` | `#6E6128` | 주의 글자 |
| `warningSoft` | `#F3EFD6` | 옅은 주의 면 |
| `danger` | `#B8433A` | 경고 글자와 테두리. 필수 항목을 빠뜨린 안내처럼 바로 고쳐야 할 때만 |

화면 바탕은 `background`, 카드는 `card`, 정답·오답의 큰 글자 면은 `correctFill` / `wrongFill`이다.

로그인 버튼만 회사 색을 쓴다. 카카오 `kakaoYellow` `#FEE500` / `kakaoSymbol` `#000000` / `kakaoLabel` `#000000` 85%, Apple `appleBlack` `#000000` / `appleLabel` `#FFFFFF`, Google `googleFill` `#FFFFFF` / `googleLabel` `#1F1F1F` / `googleBorder` `#747775`.

로그인 버튼의 로고는 각 회사 공식 파일만 쓴다. 카카오 말풍선 심볼과 Apple 로고는 공식 SVG의 경로를 그대로 옮긴 `SocialLogos`, Google "G"는 공식 PNG(`composeResources/drawable/google_g.png`). 회사 색은 꺼진 상태에서도 바꾸지 않는다.
