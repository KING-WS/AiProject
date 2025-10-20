// 전역 변수
let uploadedFilename = null;
let isPdfUploaded = false;
let isRecording = false;
let recognition = null;

// 캐시 변수
let cachedSummary = null;
let cachedQuiz = null;


// PDF 분석기 관련 기능을 관리하는 JavaScript 객체
const pdfAnalyzer = {
    /**
     * 페이지 로딩 시 초기화를 담당하는 함수.
     */
    init: function() {
        document.getElementById('uploadBtn').addEventListener('click', () => this.uploadAndAnalyze());
        document.getElementById('summaryBtn').addEventListener('click', () => this.getSummary());
        document.getElementById('quizBtn').addEventListener('click', () => this.getQuiz());
        document.getElementById('chatBtn').addEventListener('click', () => this.startChat());
        document.getElementById('chat-send').addEventListener('click', () => this.sendMessage());
        document.getElementById('record-btn').addEventListener('click', () => this.recordVoice());
        
        document.getElementById('chat-input').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.sendMessage();
        });

        this.setupSpeechRecognition();
    },

    /**
     * 음성 인식 API를 설정하는 함수.
     */
    setupSpeechRecognition: function() {
        const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
        if (SpeechRecognition) {
            recognition = new SpeechRecognition();
            recognition.lang = 'ko-KR';
            recognition.interimResults = false;

            recognition.onresult = (event) => {
                const transcript = event.results[0][0].transcript;
                document.getElementById('chat-input').value = transcript;
                this.sendMessage();
            };

            recognition.onerror = (event) => {
                console.error('Speech recognition error', event.error);
                alert('음성 인식 중 오류가 발생했습니다.');
            };

            recognition.onend = () => {
                isRecording = false;
                const recordBtn = document.getElementById('record-btn');
                recordBtn.innerText = '음성';
                recordBtn.classList.remove('btn-danger');
                recordBtn.classList.add('btn-warning');
            };
        } else {
            console.warn('이 브라우저는 음성 인식을 지원하지 않습니다.');
        }
    },

    /**
     * 음성 인식을 시작하거나 중지하는 함수.
     */
    recordVoice: function() {
        if (!recognition) {
            alert('음성 인식을 지원하지 않는 브라우저입니다.');
            return;
        }
        if (isRecording) {
            recognition.stop();
        } else {
            recognition.start();
            isRecording = true;
            const recordBtn = document.getElementById('record-btn');
            recordBtn.innerText = '듣는 중...';
            recordBtn.classList.remove('btn-warning');
            recordBtn.classList.add('btn-danger');
        }
    },

    /**
     * 텍스트를 음성으로 변환하여 출력하는 함수.
     */
    speak: function(text) {
        if ('speechSynthesis' in window) {
            window.speechSynthesis.cancel();
            const utterance = new SpeechSynthesisUtterance(text);
            utterance.lang = 'ko-KR';
            window.speechSynthesis.speak(utterance);
        } else {
            console.warn('이 브라우저는 음성 출력을 지원하지 않습니다.');
        }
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

        const uploadBtn = document.getElementById('uploadBtn');
        uploadBtn.disabled = true;
        uploadBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> 분석 중...';

        fetch('/springaiTest/pdf/upload', {
            method: 'POST',
            body: formData
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.message || '파일 업로드/분석에 실패했습니다.') });
            }
            return response.json();
        })
        .then(data => {
            alert("PDF 분석이 완료되었습니다. 이제 아래 버튼들을 사용할 수 있습니다.");
            uploadedFilename = data.filename;
            isPdfUploaded = true;
            
            // 새 파일이 업로드되었으므로 캐시를 초기화합니다.
            cachedSummary = null;
            cachedQuiz = null;
            document.getElementById('chat-box').innerHTML = ''; // 채팅 기록도 초기화

            document.getElementById('analysis-controls').style.display = 'block';
        })
        .catch(error => {
            console.error('Upload error:', error);
            alert(error.message);
        })
        .finally(() => {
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
        this.showContainer('summary-container');
        const summaryContent = document.getElementById('summary-content');

        // 1. 캐시 확인
        if (cachedSummary) {
            summaryContent.innerHTML = cachedSummary;
            console.log('캐시된 요약 결과를 표시합니다.');
            return;
        }

        // 2. 캐시가 없으면 API 호출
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
            const summaryHtml = `<pre>${data.summary}</pre>`;
            summaryContent.innerHTML = summaryHtml;
            // 3. 결과를 캐시에 저장
            cachedSummary = summaryHtml;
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
        this.showContainer('quiz-container');
        const quizContent = document.getElementById('quiz-content');

        // 1. 캐시 확인
        if (cachedQuiz) {
            quizContent.innerHTML = cachedQuiz;
            // '정답 보기' 버튼에 다시 이벤트 리스너를 추가해야 함
            this.addQuizEventListeners(quizContent);
            console.log('캐시된 퀴즈 결과를 표시합니다.');
            return;
        }

        // 2. 캐시가 없으면 API 호출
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
                const jsonString = data.quiz;
                const startIndex = jsonString.indexOf('{');
                const endIndex = jsonString.lastIndexOf('}');
                const cleanedJsonString = jsonString.substring(startIndex, endIndex + 1);

                const quizData = JSON.parse(cleanedJsonString);
                quizContent.innerHTML = '';
                let quizHtml = '';

                quizData.questions.forEach((q, index) => {
                    quizHtml += `
                        <div class="mb-4">
                            <h5>${index + 1}. ${q.question}</h5>
                            <ul class="list-group">
                                ${q.options.map(opt => `<li class="list-group-item">${opt}</li>`).join('')}
                            </ul>
                            <button class="btn btn-sm btn-outline-primary mt-2">정답 보기</button>
                            <p class="correct-answer" style="display:none; color: green; margin-top: 5px;">정답: ${q.answer}</p>
                        </div>
                    `;
                });
                quizContent.innerHTML = quizHtml;
                // 3. 결과를 캐시에 저장
                cachedQuiz = quizHtml;
                this.addQuizEventListeners(quizContent);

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

    addQuizEventListeners: function(quizContent) {
        quizContent.querySelectorAll('.btn-outline-primary').forEach(button => {
            button.addEventListener('click', (e) => {
                const answerEl = e.target.nextElementSibling;
                answerEl.style.display = (answerEl.style.display === 'none') ? 'block' : 'none';
            });
        });
    },

    // ... (startChat, sendMessage 및 나머지 함수는 이전과 동일) ...
    startChat: function() {
        if (!isPdfUploaded) {
            alert('먼저 PDF 파일을 업로드해주세요.');
            return;
        }
        this.showContainer('chat-container');
        const chatBox = document.getElementById('chat-box');
        if (chatBox.children.length === 0) {
            const welcomeMsg = 'PDF 내용에 대해 무엇이든 물어보세요!';
            this.addMessageToChatBox('ai', welcomeMsg);
            this.speak(welcomeMsg);
        }
    },
    sendMessage: function() {
        const chatInput = document.getElementById('chat-input');
        const question = chatInput.value.trim();
        if (!question || !isPdfUploaded) return;

        this.addMessageToChatBox('user', question);
        chatInput.value = '';
        chatInput.disabled = true;

        const thinkingMessageId = 'thinking-' + Date.now();
        this.addMessageToChatBox('ai', '답변을 생각 중입니다...', thinkingMessageId);

        const params = new URLSearchParams();
        params.append('filename', uploadedFilename);
        params.append('question', question);

        fetch('/springaiTest/pdf/ask', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: params
        })
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.message || '질문 답변 실패') });
            }
            return response.json();
        })
        .then(data => {
            this.updateMessageInChatBox(thinkingMessageId, data.answer);
            this.speak(data.answer);
        })
        .catch(error => {
            console.error('Ask question error:', error);
            const errorMsg = '죄송합니다, 답변을 생성하는 중 오류가 발생했습니다.';
            this.updateMessageInChatBox(thinkingMessageId, errorMsg);
            this.speak(errorMsg);
        })
        .finally(() => {
            chatInput.disabled = false;
            chatInput.focus();
        });
    },
    addMessageToChatBox: function(sender, message, messageId = null) {
        const chatBox = document.getElementById('chat-box');
        const messageDiv = document.createElement('div');
        messageDiv.className = `chat-message ${sender}-message`;
        if (messageId) {
            messageDiv.id = messageId;
        }
        
        const messageContent = document.createElement('div');
        messageContent.className = 'message-content';
        messageContent.innerText = message;
        
        messageDiv.appendChild(messageContent);
        chatBox.appendChild(messageDiv);
        chatBox.scrollTop = chatBox.scrollHeight;
    },
    updateMessageInChatBox: function(messageId, newMessage) {
        const messageEl = document.getElementById(messageId);
        if (messageEl) {
            const messageContent = messageEl.querySelector('.message-content');
            if (messageContent) {
                messageContent.innerText = newMessage;
            }
        }
    },
    showContainer: function(containerIdToShow) {
        const containers = ['summary-container', 'quiz-container', 'chat-container'];
        containers.forEach(id => {
            document.getElementById(id).style.display = (id === containerIdToShow) ? 'block' : 'none';
        });
    }
};

document.addEventListener('DOMContentLoaded', () => {
    pdfAnalyzer.init();
});
