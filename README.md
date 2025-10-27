# Spring AI 기반 AI 스터디 애플리케이션

> Spring AI 프레임워크를 활용, 학습 효율을 극대화하는 지능형 스터디 지원 웹 애플리케이션.

---

## 👥 팀원
- 김우성
- 정승혁
- 구민우
- 신창영

---

## ✨ 주요 기능
### 📅 AI 스터디 플래너
-   **자연어 기반 계획 생성**: "3일 안에 스프링 부트 마스터하기" 등 자연어 목표 입력 시, AI가 일일 학습 계획을 생성하고 캘린더에 자동 등록함.
-   **음성 인식 입력**: 음성 인식을 통해 학습 목표 입력 및 계획 생성을 지원함.
-   **통합 캘린더 뷰**: AI 생성 계획과 사용자 직접 추가 일정을 단일 캘린더에서 통합 관리함.

### 📄 PDF 문서 분석기
-   **문서 기반 질의응답 (RAG)**: PDF 학습 자료 업로드 후, 문서 내용에 대해 질의응답이 가능함.
-   **핵심 내용 요약**: 버튼 클릭으로 문서 전체의 핵심 내용을 요약하는 기능 제공.
-   **자동 퀴즈 생성**: 문서 내용을 기반으로 AI가 객관식 퀴즈를 자동 생성하여 학습 이해도 점검을 도움.
-   **음성 상호작용**: 음성으로 질문하고 AI의 답변을 음성으로 수신 가능함.

### ⏱️ 순공 타이머
-   **학습 시간 측정**: 순수 공부 시간을 측정 및 기록하여 학습 패턴 관리.
-   **AI 기반 동기부여**: 타이머 종료 시, AI가 학습 시간에 대한 격려 및 휴식을 제안하는 메시지를 제공하여 동기 부여.

---

## 🛠️ 기술 스택

| 구분 | 기술 스택 |
| :--- | :--- |
| **Backend** | `Java`, `Spring Boot`, `Spring AI`, `MyBatis`, `PostgreSQL` |
| **Frontend** | `JSP`, `JavaScript (ES6+)`, `jQuery`, `Bootstrap`, `FullCalendar.js` |
| **AI** | `OpenAI (gpt-4o-mini)`, `Embedding Models`, `RAG (검색 증강 생성)` |
| **Database** | `PostgreSQL`, `Pgvector` (벡터 데이터 저장 및 검색) |
| **ETC** | `Web Speech API` (음성 인식/출력), `Jasypt` (설정 파일 암호화) |

---

## 🚀 기술적 특징

-   **RAG (검색 증강 생성) 아키텍처**
    PDF 분석 기능에 RAG 패턴을 적용하여 **환각(Hallucination) 현상을 최소화**하고 정보 정확도를 향상시킴. 문서 업로드 시 텍스트를 의미 단위로 분할(Chunking), `Pgvector` DB에 벡터로 저장 후 질문과 가장 관련 높은 내용을 기반으로 답변을 생성함.

-   **동적 프롬프트 엔지니어링**
    사용자의 자연어 입력을 바탕으로, AI가 **구조화된 JSON 데이터를 반환**하도록 시스템 프롬프트를 동적으로 구성함. 이를 통해 AI 응답을 안정적으로 파싱하여 서비스에 활용.

-   **음성 인터페이스 (Web Speech API)**
    `webkitSpeechRecognition`과 `speechSynthesis` API를 활용하여 키보드 없이 **음성만으로 AI와 상호작용**이 가능하도록 구현함.

-   **비동기 통신 기반의 동적 UI**
    모든 AI 기능 요청은 `Fetch API`와 `AJAX`를 통해 비동기 처리. AI 응답 처리 중에도 UI 사용이 가능하며, 결과 반환 시 **실시간으로 화면을 업데이트**하여 사용자 경험을 개선함.

---

## 📂 프로젝트 구조
<img width="511" height="335" alt="image" src="https://github.com/user-attachments/assets/0eca5b32-b7ee-4a18-8dbe-4f897782e151" />

## 화면 기능
<img width="1900" height="895" alt="image" src="https://github.com/user-attachments/assets/3a454bb2-d298-40e9-a883-85605454e41b" />

## 캘린더 AI
<img width="1900" height="895" alt="image" src="https://github.com/user-attachments/assets/caed541e-b534-4400-96fb-89ac3d0cb78f" />

상세시간표
<img width="1892" height="816" alt="image" src="https://github.com/user-attachments/assets/0fedbde7-2df5-4cb1-aaa6-89c2efcdd929" />

## 파일분석하기
요약
<img width="1917" height="511" alt="image" src="https://github.com/user-attachments/assets/338b87c0-98fd-49e6-a992-86fa65efa09f" />
퀴즈생성
<img width="1903" height="657" alt="image" src="https://github.com/user-attachments/assets/837fbda2-8687-43a7-9a49-b4ac32ca115c" />
질의응답
<img width="1904" height="711" alt="image" src="https://github.com/user-attachments/assets/501f6337-fd5e-45f5-8dbb-38d67b701dcb" />

## 순공터이머
<img width="1903" height="649" alt="image" src="https://github.com/user-attachments/assets/eafb58f6-79ba-4a29-97ff-04c68e3ee8d9" />

<img width="1904" height="652" alt="image" src="https://github.com/user-attachments/assets/ffba9351-ccbb-4831-8bd5-9a09249998dd" />

<img width="1919" height="711" alt="image" src="https://github.com/user-attachments/assets/af288869-edc6-4f88-8fc5-4a979f02e05d" />



