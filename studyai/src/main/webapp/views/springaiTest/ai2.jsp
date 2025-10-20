<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    #stopwatch {
        font-size: 3em;
        font-family: 'Courier New', Courier, monospace;
        color: #333;
    }
    #status {
        font-size: 1.5em;
        font-weight: bold;
    }
    .studying {
        color: green;
    }
    .not-studying {
        color: red;
    }
</style>

<script>
    let ai2 = {
        timerInterval: null,
        startTime: 0,
        elapsedTime: 0,
        isRunning: false,
        analysisInterval: null,

        init: function () {
            this.previewCamera('video');
            this.resetTimer();

            // 5초마다 학습 상태 분석
            this.analysisInterval = setInterval(() => {
                this.captureFrame("video", (pngBlob) => {
                    this.send(pngBlob);
                });
            }, 5000); // 5초
        },

        previewCamera: function (videoId) {
            const video = document.getElementById(videoId);
            navigator.mediaDevices.getUserMedia({video: true})
                .then((stream) => {
                    video.srcObject = stream;
                    video.play();
                })
                .catch((error) => {
                    console.error('카메라 접근 에러:', error);
                });
        },

        captureFrame: function (videoId, handleFrame) {
            const video = document.getElementById(videoId);
            const canvas = document.createElement('canvas');
            canvas.width = video.videoWidth;
            canvas.height = video.videoHeight;
            const context = canvas.getContext('2d');
            context.drawImage(video, 0, 0, canvas.width, canvas.height);
            canvas.toBlob((blob) => {
                handleFrame(blob);
            }, 'image/png');
        },

        send: async function (pngBlob) {
            const formData = new FormData();
            formData.append('attach', pngBlob, 'frame.png');

            try {
                const response = await fetch('/study/check', {
                    method: "post",
                    body: formData
                });

                if (response.ok) {
                    const result = await response.json();
                    this.updateStatus(result.status);
                } else {
                    this.updateStatus('ANALYSIS_NEGATIVE');
                }
            } catch (error) {
                console.error("Error sending frame for analysis:", error);
                this.updateStatus('ANALYSIS_NEGATIVE');
            }
        },

        updateStatus: function(status) {
            const statusEl = $('#status');
            if (status === 'ANALYSIS_POSITIVE') { // 새로운 암호 확인
                statusEl.text('공부 중').removeClass('not-studying').addClass('studying');
                this.startTimer();
            } else {
                statusEl.text('자리 비움 / 다른 행동 중').removeClass('studying').addClass('not-studying');
                this.stopTimer();
            }
        },

        startTimer: function () {
            if (!this.isRunning) {
                this.startTime = Date.now() - this.elapsedTime;
                this.timerInterval = setInterval(() => this.updateTimer(), 1000);
                this.isRunning = true;
            }
        },

        stopTimer: function () {
            if (this.isRunning) {
                clearInterval(this.timerInterval);
                this.isRunning = false;
            }
        },

        resetTimer: function () {
            this.stopTimer();
            this.elapsedTime = 0;
            this.updateTimer();
        },

        updateTimer: function () {
            if (this.isRunning) {
                const now = Date.now();
                this.elapsedTime = now - this.startTime;
            }
            console.log('elapsedTime:', this.elapsedTime, 'Formatted:', this.formatTime(this.elapsedTime));
            document.getElementById('stopwatch').innerText = this.formatTime(this.elapsedTime);
        },

        formatTime: function (ms) {
            const totalSeconds = Math.floor(ms / 1000);
            const hours = Math.floor(totalSeconds / 3600).toString().padStart(2, '0');
            const minutes = Math.floor((totalSeconds % 3600) / 60).toString().padStart(2, '0');
            const seconds = (totalSeconds % 60).toString().padStart(2, '0');
            return hours + ":" + minutes + ":" + seconds;
        }
    }

    $(() => {
        ai2.init();
    });
</script>


<div class="col-sm-10">
    <h2>자동 공부 시간 측정</h2>
    <p>카메라를 통해 학습 상태를 감지하여 스톱워치를 자동으로 제어합니다.</p>

    <div class="row">
        <div class="col-sm-12">
            <div class="text-center">
                <div id="stopwatch">00:00:00</div>
                <div id="status" class="not-studying">자리 비움 / 다른 행동 중</div>
            </div>
            <hr>
            <div class="container p-3 my-3 border">
                <div class="row">
                    <div class="col-sm-12 text-center">
                        <video id="video" src="" style="max-width: 100%; height: auto; border-radius: 8px;" autoplay muted playsinline></video>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
