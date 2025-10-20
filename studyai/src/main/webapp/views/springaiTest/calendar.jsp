<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<script>

    let ai2center = {
        init:function(){
            this.display();
        },
        display:function(){
            let calendarEl = document.getElementById('calendar');
            let calendar = new FullCalendar.Calendar(calendarEl, {
                locale: 'ko', // 언어를 한국어로 설정
                timeZone: 'UTC',
                initialView: 'dayGridMonth',
                editable: true,
                selectable: true,

                // 1. 여러 이벤트 소스 통합 및 URL 설정
                eventSources: [
                    {
                        url: '/api/events', // 직접 추가한 일반 일정
                        color: '#3788d8',   // 파란색 계열
                        textColor: 'white',
                        eventDataTransform: function(event) {
                            // FullCalendar의 end 날짜는 exclusive이므로, 표시에 하루를 더해줍니다.
                            let adjustedEnd = event.end;
                            if (event.end) {
                                const endDate = new Date(event.end);
                                endDate.setDate(endDate.getDate() + 1);
                                adjustedEnd = endDate.toISOString().split('T')[0];
                            }
                            return {
                                ...event,
                                end: adjustedEnd,
                                url: '/springaiTest/calendermemo?id=' + event.id // 상세 페이지로 이동할 URL
                            };
                        }
                    },
                    {
                        url: '/api/study-plans', // AI가 생성한 스터디 플랜
                        color: '#28a745',   // 녹색 계열
                        textColor: 'white',
                        eventDataTransform: function(plan) {
                            // FullCalendar의 end 날짜는 exclusive이므로, 표시에 하루를 더해줍니다.
                            const endDate = new Date(plan.end);
                            endDate.setDate(endDate.getDate() + 1);
                            const adjustedEnd = endDate.toISOString().split('T')[0];

                            return {
                                ...plan,
                                end: adjustedEnd,
                                url: '/springaiTest/memo?id=' + plan.id // 상세 페이지로 이동할 URL
                            };
                        }
                    }
                ],

                // 2. 일정 생성 (기존과 동일)
                select: function(info) {
                    let title = prompt('일정 제목을 입력하세요:');
                    if (title) {
                        $.ajax({
                            url: '/api/events',
                            type: 'POST',
                            contentType: 'application/json',
                            data: JSON.stringify({
                                title: title,
                                start: info.startStr,
                                end: info.endStr
                            }),
                            success: function() {
                                calendar.refetchEvents();
                            }
                        });
                    }
                }
                // 3. eventClick 핸들러는 제거하고 eventDataTransform으로 대체함
            });
            calendar.render();
        }
    }
    $(()=> {
        ai2center.init();
    });

</script>
<div class="col-sm-10">
    <h2>AI2 Structured Chat System</h2>
    <div id='calendar'></div>

</div>