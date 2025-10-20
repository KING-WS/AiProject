<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css' rel='stylesheet'>
<link href='https://cdn.jsdelivr.net/npm/bootstrap-icons@1.8.1/font/bootstrap-icons.css' rel='stylesheet'>
<script src='https://cdn.jsdelivr.net/npm/fullcalendar@6.1.11/index.global.min.js'></script>

<style>
    /* Optional: Custom styles for the calendar */
    #calendar {
        max-width: 1100px;
        margin: 40px auto;
    }
</style>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        var calendarEl = document.getElementById('calendar');
        var calendar = new FullCalendar.Calendar(calendarEl, {
            themeSystem: 'bootstrap5',
            initialView: 'dayGridMonth',
            headerToolbar: {
                left: 'prev,next today',
                center: 'title',
                right: 'dayGridMonth,timeGridWeek,listDay'
            },
            events: '/api/study-logs', // Fetch aggregated study plan data
            eventColor: '#28a745', // A nice green color for study events
            eventDidMount: function(info) {
                // Tooltip or other interactions can be added here
            }
        });
        calendar.render();
    });
</script>

<div class="col-sm-10">
    <h2>학습 시간 캘린더</h2>
    <p>일별 총 학습 시간 기록입니다.</p>
    <div id='calendar'></div>
</div>
