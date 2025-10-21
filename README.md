# 🧠 Spring AI 기반 AI 스터디 애플리케이션

> Spring AI 프레임워크를 활용하여 학습 효율을 극대화하는 지능형 스터디 지원 웹 애플리케이션입니다.

---

## ✨ 주요 기능 (Features)

### 📅 AI 스터디 플래너
-   **🤖 자연어 기반 계획 생성**: "3일 안에 스프링 부트 마스터하기"와 같이 목표를 입력하면, AI가 구체적인 일일 학습 계획을 생성하여 캘린더에 자동으로 등록합니다.
-   **🎙️ 음성 인식 입력**: 키보드 대신 음성으로 학습 목표를 말하여 간편하게 계획을 생성할 수 있습니다.
-   **🎨 통합 캘린더 뷰**: AI가 생성한 계획(🟩)과 사용자가 직접 추가한 일정(🟦)을 하나의 캘린더에서 통합 관리합니다.

### 📄 PDF 문서 분석기
-   **🔍 문서 기반 질의응답 (RAG)**: PDF 학습 자료를 업로드하고, "이 논문의 결론이 뭐야?"처럼 문서 내용에 대해 자유롭게 질문하고 정확한 답변을 얻을 수 있습니다.
-   **📝 핵심 내용 요약**: 버튼 클릭 한 번으로 문서 전체의 핵심 내용을 빠르게 요약합니다.
-   **✍️ 자동 퀴즈 생성**: 문서 내용을 바탕으로 AI가 객관식 퀴즈를 자동으로 생성하여 학습 이해도를 높여줍니다.
-   **🎤 음성 상호작용**: 음성으로 질문하고 AI의 답변을 음성으로 들을 수 있어 편리합니다.

### ⏱️ 순공 타이머
-   **📈 학습 시간 측정**: 순수 공부 시간을 측정하고 기록하여 학습 패턴을 체계적으로 관리합니다.
-   **💬 AI 기반 동기부여**: 타이머 종료 시, AI가 학습 시간에 대한 격려나 효과적인 휴식을 제안하는 메시지를 제공하여 학습 동기를 유지시켜 줍니다.

---

## 🛠️ 기술 스택 (Tech Stack)

| 구분 | 기술 스택 |
| :--- | :--- |
| **Backend** | `Java`, `Spring Boot`, `Spring AI`, `MyBatis`, `PostgreSQL` |
| **Frontend** | `JSP`, `JavaScript (ES6+)`, `jQuery`, `Bootstrap`, `FullCalendar.js` |
| **AI** | `OpenAI (gpt-4o-mini)`, `Embedding Models`, `RAG (검색 증강 생성)` |
| **Database** | `PostgreSQL`, `Pgvector` (벡터 데이터 저장 및 검색) |
| **ETC** | `Web Speech API` (음성 인식/출력), `Jasypt` (설정 파일 암호화) |

---

## 🚀 기술적 특징 (Technical Highlights)

-   **RAG (검색 증강 생성) 아키텍처**
    PDF 분석 기능은 RAG 패턴을 적용하여 **환각(Hallucination)을 최소화**하고 정보의 정확도를 높였습니다. 문서 업로드 시 텍스트를 의미 단위로 분할(Chunking)하고, `Pgvector` DB에 벡터로 저장하여 질문과 가장 관련 높은 내용을 기반으로 답변을 생성합니다.

-   **동적 프롬프트 엔지니어링**
    사용자의 자연어 목표를 AI가 이해하고 **구조화된 JSON 데이터를 반환**하도록 시스템 프롬프트를 동적으로 구성합니다. 이를 통해 AI의 응답을 안정적으로 파싱하여 서비스에 활용합니다.

-   **음성 인터페이스 (Web Speech API)**
    `webkitSpeechRecognition`(음성→텍스트)과 `speechSynthesis`(텍스트→음성) API를 활용하여 키보드 없이 **음성만으로 AI와 상호작용**이 가능하도록 구현했습니다.

-   **비동기 통신 기반의 동적 UI**
    모든 AI 기능 요청은 `Fetch API`와 `AJAX`를 통해 비동기 처리됩니다. AI가 응답을 생성하는 동안에도 사용자는 다른 작업을 할 수 있으며, 결과가 반환되면 **실시간으로 화면이 업데이트**되어 우수한 사용자 경험을 제공합니다.

---

## 📂 프로젝트 구조 (Project Structure)
studyai ├── src │ ├── main │ │ ├── java/edu/sm/app │ │ │ ├── controller # API 엔드포인트 및 페이지 라우팅 │ │ │ ├── service # 비즈니스 로직 (AI 연동 포함) │ │ │ └── repository # 데이터베이스 접근 (MyBatis Mapper) │ │ ├── resources │ │ │ ├── static/js # 공용 JavaScript 파일 (pdf.js 등) │ │ │ ├── mapper # MyBatis XML 매퍼 │ │ │ ├── sql # DDL 스크립트 (calendar.sql) │ │ │ └── application.yml # Spring Boot 설정 │ │ └── webapp/views │ │ └── springaiTest │ │ ├── center.jsp # AI 스터디 플래너 (메인) │ │ ├── pdf.jsp # PDF 분석기 UI │ │ ├── ai2.jsp # 순공 타이머 UI │ │ └── left.jsp # 기능 선택 메뉴 │ └── test └── pom.xml
