<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    /* AI 플래너 버튼에 border-radius 적용 */
    #start-voice-btn,
    #generate-plan-btn {
        border-radius: 0.25rem;
    }
</style>

<script>
    // 캘린더 및 플래너 로직 통합 관리
    let ai2center = {
        calendar: null, // 캘린더 인스턴스

        init: function() {
            this.display();
        },

        // 캘린더 UI 초기화
        display: function() {
            let calendarEl = document.getElementById('calendar');
            this.calendar = new FullCalendar.Calendar(calendarEl, {
                locale: 'ko', // 언어를 한국어로 설정
                timeZone: 'UTC',
                initialView: 'dayGridMonth',
                editable: true,
                selectable: true,
                // eventSources를 사용하여 이벤트 소스를 명확하게 관리합니다.
                eventSources: [
                    {
                        url: '/api/events',
                        color: '#3788d8', // 일반 일정은 파란색
                        textColor: 'white',
                        // CalendarEvent를 클릭하면 studyPlanId가 있으면 memo.jsp로, 없으면 calendar-detail로 이동하도록 수정합니다.
                        eventDataTransform: function(event) {
                            let targetUrl;
                            if (event.studyPlanId) {
                                targetUrl = '/springaiTest/memo?id=' + event.studyPlanId;
                            } else {
                                targetUrl = '/springaiTest/calendar-detail?id=' + event.id + '&title=' + encodeURIComponent(event.title);
                            }
                            return {
                                ...event,
                                url: targetUrl
                            };
                        }
                    },
                    {
                        url: '/api/study-plans',
                        color: '#28a745', // 스터디 계획은 초록색
                        textColor: 'white',
                        // 서버에서 받은 데이터에 클릭 시 이동할 URL을 추가하고, end 날짜를 조정합니다.
                        eventDataTransform: function(plan) {
                            // FullCalendar의 end 날짜는 exclusive이므로, 표시에 하루를 더해줍니다.
                            const endDate = new Date(plan.end);
                            endDate.setDate(endDate.getDate() + 1);
                            const adjustedEnd = endDate.toISOString().split('T')[0];

                            return {
                                ...plan,
                                end: adjustedEnd, // 조정된 end 날짜 사용
                                url: '/springaiTest/memo?id=' + plan.id + '&title=' + encodeURIComponent(plan.title)
                            };
                        }
                    }
                ],
                // 날짜 클릭 시 add.jsp로 이동
                select: function(info) {
                    if (confirm("일정을 추가 하시겠습니까?")) {
                        window.location.href = '/springaiTest/add?start=' + info.startStr + '&end=' + info.endStr;
                    }
                }
            });
            this.calendar.render();
        }
    };

    // 페이지 로드 시 실행
    $(() => {
        // AJAX GET 요청에 대한 브라우저 캐시를 비활성화합니다.
        // FullCalendar가 이벤트를 다시 가져올 때 항상 서버에서 최신 데이터를 받도록 보장합니다.
        $.ajaxSetup({ cache: false });

        ai2center.init();

        $('#generate-plan-btn').click(() => {
            const prompt = $('#study-prompt').val();
            if (!prompt) {
                alert('공부할 내용을 입력해주세요.');
                return;
            }
            $('#generate-plan-btn').text('생성 중...').prop('disabled', true);
            $.ajax({
                url: '/api/study-planner',
                type: 'POST',
                contentType: 'text/plain; charset=utf-8',
                data: prompt,
                success: () => {
                    alert("스터디 계획이 생성되었습니다.");
                    // AI 계획 생성 성공 시, 모든 이벤트 소스를 다시 불러와 캘린더를 갱신합니다.
                    ai2center.calendar.refetchEvents();
                },
                error: () => alert('계획 생성 중 오류가 발생했습니다. AI 서비스 상태 또는 서버 로그를 확인해주세요.'),
                complete: () => $('#generate-plan-btn').text('계획 생성').prop('disabled', false)
            });
        });

        // --- 음성 인식 기능 추가 ---
        const recognition = window.webkitSpeechRecognition ? new webkitSpeechRecognition() : null;
        if (recognition) {
            recognition.lang = 'ko-KR'; // 한국어 설정
            recognition.interimResults = false; // 중간 결과는 받지 않음
            recognition.maxAlternatives = 1;

            const studyPrompt = $('#study-prompt');
            const voiceBtn = $('#start-voice-btn');

            recognition.onstart = function() {
                voiceBtn.text('음성 인식 중...').prop('disabled', true);
            };

            recognition.onspeechend = function() {
                recognition.stop();
            };

            recognition.onend = function() {
                voiceBtn.text('음성으로 입력').prop('disabled', false);
            };

            recognition.onresult = function(event) {
                const transcript = event.results[0][0].transcript;
                // 기존 내용에 이어서 추가합니다.
                studyPrompt.val(studyPrompt.val() + transcript);
            };

            recognition.onerror = function(event) {
                alert('음성 인식 오류: ' + event.error);
                voiceBtn.text('음성으로 입력').prop('disabled', false);
            };

            $('#start-voice-btn').click(() => {
                recognition.start();
            });

        } else {
            // 음성 인식을 지원하지 않는 브라우저의 경우 버튼을 숨깁니다.
            $('#start-voice-btn').hide();
            console.log('음성 인식이 지원되지 않는 브라우저입니다.');
        }
    });
</script>
<div class="col-10">
    <div class="container mt-4">
        <!-- 에러 메시지 표시 -->
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${errorMessage}
                <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                    <span aria-hidden="true">&times;</span>
                </button>
            </div>
        </c:if>
        
        <!-- AI 스터디 플래너 UI -->
        <div class="row mb-4">
            <div class="col-md-12">
                <div class="card">
                    <div class="card-header">
                        <h3>AI 스터디 플래너</h3>
                    </div>
                    <div class="card-body">
                        <p>AI에게 공부할 주제를 알려주면, 학습 계획을 세워 달력에 추가해줍니다.</p>
                        <div class="input-group">
                            <input type="text" id="study-prompt" class="form-control" placeholder="예: 3일 안에 스프링 부트 마스터하기">
                            <div class="input-group-append">
                                <button id="start-voice-btn" class="btn btn-info">음성으로 입력</button>
                                <button id="generate-plan-btn" class="btn btn-success ml-2">계획 생성</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 캘린더 UI (구조 변경) -->
        <div id="calendar"></div>

    </div>
</div>
