// 전역 변수로 업로드된 파일의 서버 저장 이름과 업로드 상태를 저장합니다.
let uploadedFilename = null;
let isPdfUploaded = false;

// PDF 분석기 관련 기능을 관리하는 JavaScript 객체
const pdfAnalyzer = {
    /**
     * 페이지 로딩 시 초기화를 담당하는 함수.
     * 각 버튼에 클릭 이벤트를 연결합니다.
     */
    init: function() {
        // 각 버튼 요소를 찾아서 이벤트 리스너를 추가합니다.
        document.getElementById('uploadBtn').addEventListener('click', () => this.uploadAndAnalyze());
        document.getElementById('summaryBtn').addEventListener('click', () => this.getSummary());
        document.getElementById('quizBtn').addEventListener('click', () => this.getQuiz());
        document.getElementById('chatBtn').addEventListener('click', () => this.startChat());
        document.getElementById('chat-send').addEventListener('click', () => this.sendMessage());
        document.getElementById('record-btn').addEventListener('click', () => this.recordVoice());
    },

    /**
     * PDF 파일을 서버로 업로드하고 분석을 시작하는 함수.
     */
    uploadAndAnalyze: function() {
        const pdfFile = document.getElementById('pdfFile').files[0];
        if (!pdfFile) {
            alert('PDF 파일을 선택해주세요.');
            return;
        }

        const formData = new FormData();
        formData.append('file', pdfFile);

        // '업로드' 버튼을 비활성화하고 로딩 상태를 표시 (옵션)
        const uploadBtn = document.getElementById('uploadBtn');
        uploadBtn.disabled = true;
        uploadBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 업로드 중...';

        fetch('/springaiTest/pdf/upload', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                // 서버에서 에러 응답이 온 경우
                return response.json().then(err => { throw new Error(err.message || '파일 업로드에 실패했습니다.') });
            }
            return response.json();
        })
        .then(data => {
            alert(data.message); // "파일 업로드 성공!"
            uploadedFilename = data.filename; // 서버에 저장된 파일 이름
            isPdfUploaded = true;
            document.getElementById('analysis-controls').style.display = 'block';
        })
        .catch(error => {
            console.error('Upload error:', error);
            alert(error.message);
        })
        .finally(() => {
            // 버튼 상태를 원래대로 복원
            uploadBtn.disabled = false;
            uploadBtn.innerText = '업로드 및 분석';
        });
    },

    /**
     * PDF 내용 요약을 요청하는 함수.
     */
    getSummary: function() {
        if (!isPdfUploaded || !uploadedFilename) {
            alert('먼저 PDF 파일을 업로드해주세요.');
            return;
        }
        console.log('요약하기 기능 호출 (파일: ' + uploadedFilename + ')');
        this.showContainer('summary-container');

        const summaryContent = document.getElementById('summary-content');
        summaryContent.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 요약 중...';

        const params = new URLSearchParams();
        params.append('filename', uploadedFilename);

        fetch('/springaiTest/pdf/summarize', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: params
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.message || '요약 실패') });
            }
            return response.json();
        })
        .then(data => {
            // pre 태그를 사용하여 줄바꿈과 공백을 유지하여 표시
            summaryContent.innerHTML = `<pre>${data.summary}</pre>`;
        })
        .catch(error => {
            console.error('Summary error:', error);
            summaryContent.innerText = '요약을 가져오는 중 오류가 발생했습니다: ' + error.message;
        });
    },

    /**
     * 퀴즈 생성을 요청하는 함수.
     */
    getQuiz: function() {
        if (!isPdfUploaded || !uploadedFilename) {
            alert('먼저 PDF 파일을 업로드해주세요.');
            return;
        }
        console.log('퀴즈 생성 기능 호출 (파일: ' + uploadedFilename + ')');
        this.showContainer('quiz-container');

        const quizContent = document.getElementById('quiz-content');
        quizContent.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 퀴즈 생성 중...';

        const params = new URLSearchParams();
        params.append('filename', uploadedFilename);

        fetch('/springaiTest/pdf/quiz', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: params
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.message || '퀴즈 생성 실패') });
            }
            return response.json();
        })
        .then(data => {
            try {
                // AI가 응답에 추가할 수 있는 마크다운 코드 블록 등을 정리
                const jsonString = data.quiz;
                const startIndex = jsonString.indexOf('{');
                const endIndex = jsonString.lastIndexOf('}');
                const cleanedJsonString = jsonString.substring(startIndex, endIndex + 1);

                // AI가 반환한 JSON 문자열을 실제 JSON 객체로 파싱
                const quizData = JSON.parse(cleanedJsonString);
                quizContent.innerHTML = ''; // 로딩 메시지 제거

                quizData.questions.forEach((q, index) => {
                    const questionEl = document.createElement('div');
                    questionEl.className = 'mb-4';

                    questionEl.innerHTML = `
                        <h5>${index + 1}. ${q.question}</h5>
                        <ul class="list-group">
                            ${q.options.map(opt => `<li class="list-group-item">${opt}</li>`).join('')}
                        </ul>
                        <button class="btn btn-sm btn-outline-primary mt-2">정답 보기</button>
                        <p class="correct-answer" style="display:none; color: green; margin-top: 5px;">정답: ${q.answer}</p>
                    `;

                    quizContent.appendChild(questionEl);
                });

                // '정답 보기' 버튼에 이벤트 리스너 추가
                quizContent.querySelectorAll('.btn-outline-primary').forEach(button => {
                    button.addEventListener('click', (e) => {
                        const answerEl = e.target.nextElementSibling;
                        answerEl.style.display = (answerEl.style.display === 'none') ? 'block' : 'none';
                    });
                });

            } catch (e) {
                console.error("AI가 반환한 퀴즈(JSON) 파싱 오류:", e);
                quizContent.innerText = '퀴즈를 표시하는 중 오류가 발생했습니다. AI가 유효하지 않은 형식의 데이터를 반환했을 수 있습니다.';
            }
        })
        .catch(error => {
            console.error('Quiz error:', error);
            quizContent.innerText = '퀴즈를 가져오는 중 오류가 발생했습니다: ' + error.message;
        });
    },

    /**
     * 질의응답(채팅)을 시작하는 함수.
     */
    startChat: function() {
        if (!isPdfUploaded) {
            alert('먼저 PDF 파일을 업로드해주세요.');
            return;
        }
        console.log('질의응답 시작 기능 호출 (파일: ' + uploadedFilename + ')');
        this.showContainer('chat-container');
    },

    /**
     * 채팅 메시지를 전송하는 함수.
     */
    sendMessage: function() {
        const chatInput = document.getElementById('chat-input');
        const message = chatInput.value;
        if (!message) return;

        console.log('메시지 전송:', message);
        this.addMessageToChatBox('user', message);
        chatInput.value = '';

        // 가상 AI 응답
        setTimeout(() => {
            this.addMessageToChatBox('ai', 'AI 응답이 여기에 표시됩니다. (서버 연동 필요)');
        }, 500);
    },

    /**
     * 음성 인식을 시작하는 함수.
     */
    recordVoice: function() {
        console.log('음성 녹음 기능 호출');
        alert('음성 인식 기능은 다음 단계에서 구현됩니다.');
    },

    /**
     * 채팅창에 메시지를 추가하는 함수.
     * @param {string} sender - 메시지 발신자 ('user' 또는 'ai')
     * @param {string} message - 메시지 내용
     */
    addMessageToChatBox: function(sender, message) {
        const chatBox = document.getElementById('chat-box');
        const messageDiv = document.createElement('div');
        messageDiv.className = `chat-message ${sender}-message`;
        
        const messageContent = document.createElement('div');
        messageContent.className = 'message-content';
        messageContent.innerText = message;
        
        messageDiv.appendChild(messageContent);
        chatBox.appendChild(messageDiv);
        chatBox.scrollTop = chatBox.scrollHeight;
    },

    /**
     * 특정 컨테이너만 보여주고 나머지는 숨기는 함수.
     * @param {string} containerIdToShow - 보여줄 컨테이너의 ID
     */
    showContainer: function(containerIdToShow) {
        const containers = ['summary-container', 'quiz-container', 'chat-container'];
        containers.forEach(id => {
            document.getElementById(id).style.display = (id === containerIdToShow) ? 'block' : 'none';
        });
    }
};

// HTML 문서가 모두 로드된 후 pdfAnalyzer.init() 함수를 실행하여 스크립트를 초기화합니다.
document.addEventListener('DOMContentLoaded', () => {
    pdfAnalyzer.init();
});