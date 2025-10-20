<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css' rel='stylesheet'>
<link href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.8.1/font/bootstrap-icons.css' rel='stylesheet'>
<script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.11/index.global.min.js'></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>

<style>
    #calendar {
        max-width: 1100px;
        margin: 40px auto;
    }
    .fc-event {
        cursor: pointer; /* 클릭 가능함을 나타내는 커서 모양 */
    }
</style>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const calendarEl = document.getElementById('calendar');
        const detailModalEl = document.getElementById('detailModal');
        const detailModal = new bootstrap.Modal(detailModalEl);
        const modalTitle = document.getElementById('modalDate');
        const modalBody = document.getElementById('modalDetails');

        const calendar = new FullCalendar.Calendar(calendarEl, {
            locale: 'ko', // 언어를 한국어로 설정
            themeSystem: 'bootstrap5',
            initialView: 'dayGridMonth',
            headerToolbar: {
                left: 'prev,next today',
                center: 'title',
                right: 'dayGridMonth,timeGridWeek,listDay'
            },
            events: '/api/study-logs',
            eventColor: '#28a745',

            eventClick: function(info) {
                info.jsEvent.preventDefault(); // 브라우저의 기본 동작 방지

                const startDate = info.event.start;
                const year = startDate.getFullYear();

                // 'padStart'를 대체하는 옛날 방식
                const month = ('0' + (startDate.getMonth() + 1)).slice(-2);
                const day = ('0' + startDate.getDate()).slice(-2);

                // 백틱(`)을 사용하지 않고 문자열을 합치는 옛날 방식
                const date = year + '-' + month + '-' + day;

                modalTitle.textContent = date + " 학습 기록";
                modalBody.innerHTML = '<div class="d-flex justify-content-center"><div class="spinner-border" role="status"><span class="visually-hidden">Loading...</span></div></div>';
                detailModal.show();

                // 'date' 변수가 올바르게 생성되어 서버로 전송됩니다.
                fetch('/api/study-logs/by-date?date=' + date)
                    .then(response => response.json())
                    .then(data => {
                        if (data && data.length > 0) {
                            let content = '<ul class="list-group">';
                            data.forEach(log => {
                                const startTime = new Date(log.startTime).toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' });
                                const endTime = new Date(log.endTime).toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' });
                                const duration = Math.round((new Date(log.endTime) - new Date(log.startTime)) / 60000);
                                content += '<li class="list-group-item d-flex justify-content-between align-items-center">'
                                    + startTime + ' ~ ' + endTime
                                    + '<span class="badge bg-primary rounded-pill">' + duration + '분</span>'
                                    + '</li>';
                            });
                            content += '</ul>';
                            modalBody.innerHTML = content;
                        } else {
                            modalBody.innerHTML = '<p class="text-center">해당 날짜의 학습 기록이 없습니다.</p>';
                        }
                    })
                    .catch(error => {
                        console.error("Error fetching details:", error);
                        modalBody.innerHTML = '<p class="text-center text-danger">상세 기록을 불러오는 중 오류가 발생했습니다.</p>';
                    });
            }
        });
        calendar.render();
    });
</script>

<div class="col-sm-10">
    <h2>학습 시간 캘린더</h2>
    <p>일별 총 학습 시간 기록입니다. 날짜를 클릭하여 상세 내역을 확인하세요.</p>
    <div id='calendar'></div>
</div>

<!-- 상세 기록을 보여줄 Modal -->
<div class="modal fade" id="detailModal" tabindex="-1" aria-labelledby="detailModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="detailModalLabel"><span id="modalDate"></span></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="modalDetails">
                <!-- 상세 내용이 여기에 동적으로 채워집니다. -->
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">닫기</button>
            </div>
        </div>
    </div>
</div>
