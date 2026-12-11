<div align="center">

# PostStatView

**내 velog 기록을 GitHub 프로필에, 터미널 감성으로.**

게시글 수 · 총 조회수 · 자주 쓰는 태그를 한 장의 카드로 보여줍니다.<br/>
가입도, 토큰도 필요 없습니다. **velog username 하나면 끝.**

<img src="docs/images/tokyo-night.svg" alt="PostStatView 카드 예시 (tokyo-night 테마)" width="480"/>

</div>

## 🚀 10초 만에 붙이기

아래 한 줄을 README에 붙여넣고 `{username}`만 바꾸세요.

```markdown
![velog stats](https://poststatview.60jong.dev/api/v2/velog-stat/view?username={username})
```

카드를 누르면 내 블로그로 이동하게 만들 수도 있습니다.

```markdown
[![velog stats](https://poststatview.60jong.dev/api/v2/velog-stat/view?username={username})](https://velog.io/@{username})
```

## ✨ 특징

- 🔓 **토큰 없이 조회수까지.** 공개된 정보만 사용하므로 계정 정보를 맡길 필요가 없습니다.
- 🎨 **12가지 터미널 테마.** Dracula, Nord, Tokyo Night, Catppuccin 등에서 고르세요.
- 📊 **태그 막대 그래프.** 어떤 주제를 많이 썼는지 한눈에 보입니다. (최대 5개)
- 📐 **알아서 맞춰지는 레이아웃.** 긴 태그 이름, 한글, 큰 숫자도 카드 밖으로 넘치지 않습니다.

## ⚙️ 옵션

| 파라미터 | 기본값 | 설명 |
|---|---|---|
| `username` | (필수) | velog username |
| `theme` | `github-light` | 아래 테마 중 하나 |
| `tags` | `3` | 표시할 태그 개수 (`0`~`5`) |
| `show_visitors` | `true` | `false`면 총 조회수를 숨깁니다 |

```markdown
![velog stats](https://poststatview.60jong.dev/api/v2/velog-stat/view?username={username}&theme=dracula&tags=5)
```

## 🎨 테마

| `github-light` | `github-dark` |
|:---:|:---:|
| <img src="docs/images/github-light.svg" alt="github-light" width="400"/> | <img src="docs/images/github-dark.svg" alt="github-dark" width="400"/> |
| **`dracula`** | **`nord`** |
| <img src="docs/images/dracula.svg" alt="dracula" width="400"/> | <img src="docs/images/nord.svg" alt="nord" width="400"/> |
| **`monokai`** | **`one-dark`** |
| <img src="docs/images/monokai.svg" alt="monokai" width="400"/> | <img src="docs/images/one-dark.svg" alt="one-dark" width="400"/> |
| **`tokyo-night`** | **`gruvbox-dark`** |
| <img src="docs/images/tokyo-night.svg" alt="tokyo-night" width="400"/> | <img src="docs/images/gruvbox-dark.svg" alt="gruvbox-dark" width="400"/> |
| **`solarized-dark`** | **`solarized-light`** |
| <img src="docs/images/solarized-dark.svg" alt="solarized-dark" width="400"/> | <img src="docs/images/solarized-light.svg" alt="solarized-light" width="400"/> |
| **`catppuccin-mocha`** | **`catppuccin-latte`** |
| <img src="docs/images/catppuccin-mocha.svg" alt="catppuccin-mocha" width="400"/> | <img src="docs/images/catppuccin-latte.svg" alt="catppuccin-latte" width="400"/> |

## 🌗 GitHub 다크 모드에 맞추기

보는 사람의 화면 설정에 따라 테마가 바뀌게 할 수 있습니다.

```html
<picture>
  <source media="(prefers-color-scheme: dark)"
          srcset="https://poststatview.60jong.dev/api/v2/velog-stat/view?username={username}&theme=github-dark">
  <img alt="velog stats"
       src="https://poststatview.60jong.dev/api/v2/velog-stat/view?username={username}&theme=github-light">
</picture>
```

## ❓ 자주 묻는 질문

**조회수는 어떻게 계산하나요?**<br/>
공개된 게시글의 조회수를 모두 더한 값입니다.

**방금 쓴 글이 반영되지 않아요.**<br/>
velog 서버에 부담을 주지 않도록 결과를 캐시합니다. 반영까지 2시간 정도 걸릴 수 있습니다.

**"불러올 수 없습니다"라고 나와요.**<br/>
velog 응답에 일시적으로 문제가 있는 경우입니다. 잠시 후 다시 확인해 주세요.

## 🛠 직접 실행하기

Java 17이 필요합니다.

```bash
git clone https://github.com/60jong/PostStatView.git
cd PostStatView
./gradlew bootRun
```

`http://localhost:8080/api/v2/velog-stat/view?username={username}`에서 확인할 수 있습니다.

**기술 스택:** Java 17 · Spring Boot 2.7 · Caffeine · JUnit 5 · AWS EC2

## 💚 만든 이야기

[github-readme-stats](https://github.com/anuraghazra/github-readme-stats)에서 영감을 받아, velog를 개발 블로그로 쓰는 사람들을 위해 만들었습니다.<br/>
마음에 드셨다면 ⭐️ 하나 부탁드립니다. 원하는 테마나 기능은 [이슈](https://github.com/60jong/PostStatView/issues)로 알려주세요.

<sub>PostStatView는 velog의 공식 서비스가 아닙니다. velog의 API가 바뀌면 동작이 달라질 수 있습니다.</sub>
