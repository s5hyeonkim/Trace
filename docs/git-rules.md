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

예: `feature/wrong-note-persist`, `fix/exam-ref-https`, `chore/git-rules`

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
