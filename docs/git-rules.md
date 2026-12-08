# Trace — Git 작업 규칙

## 원칙

| 규칙 | 내용 |
| --- | --- |
| **1 feature = 1 branch** | 하나의 기능·수정·작업 단위마다 브랜치를 하나씩 둔다 |
| **base = `main`** | 새 브랜치는 항상 최신 `main`에서 분기한다 |
| **`main`에 직접 커밋 금지** | drive-by 커밋·핫픽스 포함, `main`에 바로 올리지 않는다 |
| **작은 PR** | 리뷰 가능한 범위로 쪼갠다. 무관한 리팩터·포맷만의 거대 diff 금지 |
| **시크릿 금지** | API 키, 토큰, `.env`, 자격 증명을 커밋하지 않는다 |

## 브랜치 네이밍

형식: `<type>/<short-kebab-description>`

| type | 용도 |
| --- | --- |
| `feature/` | 새 기능 |
| `fix/` | 버그 수정 |
| `chore/` | 도구·문서·빌드·잡무 (기능 변경 없음) |
| `design/` | UI·스펙·Figma 등 디자인/명세만 (앱 런타임 코드 변경 없음) |

예: `feature/wrong-note-persist`, `fix/exam-ref-https`, `chore/git-rules`, `design/homework-submit-flow`

## 클라이언트 + 백엔드

| 기본 | 내용 |
| --- | --- |
| **한 브랜치** | 같은 기능의 client(앱) + backend는 **기본으로 한 feature 브랜치**에 함께 둔다 |

| 예외 분리 | 내용 |
| --- | --- |
| 필요할 때만 | `feature/<name>-api` 와 `feature/<name>-ui`(또는 `-client`)로 나눈다 |
| 계약 순서 | **API 계약(또는 공유 타입)을 먼저** 랜딩하거나, 공유 타입을 양쪽에서 깨지지 않게 신중히 맞춘다 |
| 분리 사유 예 | 리뷰 부담, 배포 일정 불일치, 백엔드만 선행 필요 |

## 워크플로

1. `git fetch` 후 `main` 최신화  
2. `git checkout -b <type>/<name>`  
3. 해당 브랜치에서만 커밋  
4. PR → 리뷰 → `main` 머지  
5. 머지 후 로컬 브랜치 정리  

## 커밋 메시지

- 무엇을·왜 바꿨는지 한두 문장으로 명확히  
- 여러 관심사가 섞이면 커밋/PR을 나눈다  

## 금지

- `main`에 직접 push/commit  
- 한 PR에 여러 무관 feature 묶기  
- 시크릿·대용량 바이너리·로컬 전용 설정 커밋  
