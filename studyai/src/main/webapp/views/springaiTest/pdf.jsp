<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<style>
    #chat-box {
        border: 1px solid #ccc;
        padding: 10px;
        height: 400px;
        overflow-y: scroll;
        margin-bottom: 10px;
    }
    .chat-message {
        margin-bottom: 10px;
    }
    .user-message {
        text-align: right;
    }
    .user-message .message-content {
        background-color: #dcf8c6;
        padding: 8px 12px;
        border-radius: 10px;
        display: inline-block;
    }
    .ai-message {
        text-align: left;
    }
    .ai-message .message-content {
        background-color: #f1f0f0;
        padding: 8px 12px;
        border-radius: 10px;
        display: inline-block;
    }
    #summary-container, #quiz-container {
        border: 1px solid #eee;
        padding: 20px;
        margin-top: 20px;
        background-color: #f9f9f9;
        border-radius: 8px;
    }
</style>

<div class="col-sm-10">
    <h2>PDF 분석 (요약, 질의응답, 퀴즈)</h2>
    <p>PDF 파일을 업로드하고 아래 기능을 사용해보세요.</p>

    <div class="mb-3">
        <label for="pdfFile" class="form-label">PDF 파일 선택</label>
        <div class="input-group">
            <input class="form-control" type="file" id="pdfFile" accept=".pdf">
            <button id="uploadBtn" class="btn btn-primary">업로드 및 분석</button>
        </div>
    </div>

    <div id="analysis-controls" class="mt-3" style="display: none;">
        <button id="summaryBtn" class="btn btn-secondary">요약하기</button>
        <button id="quizBtn" class="btn btn-info">퀴즈 생성</button>
        <button id="chatBtn" class="btn btn-success">질의응답 시작</button>
    </div>

    <hr>

    <div id="summary-container" style="display:none;">
        <h4>PDF 요약</h4>
        <div id="summary-content"></div>
    </div>

    <div id="quiz-container" style="display:none;">
        <h4>PDF 기반 퀴즈</h4>
        <div id="quiz-content"></div>
    </div>

    <div id="chat-container" style="display:none;">
        <h4>질의응답 (Chat)</h4>
        <div id="chat-box"></div>
        <div class="input-group mt-3">
            <input type="text" id="chat-input" class="form-control" placeholder="질문을 입력하세요...">
            <button id="chat-send" class="btn btn-success">전송</button>
            <button id="record-btn" class="btn btn-warning">음성</button>
        </div>
    </div>

</div>

<script src="/js/pdf.js"></script>
