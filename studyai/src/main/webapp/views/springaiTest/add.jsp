<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    /* 버튼이 포함된 셀의 줄바꿈 방지 */
    .action-buttons {
        white-space: nowrap;
    }
    /* 버튼 간격 조정 */
    .action-buttons .btn {
        margin-right: 8px;
    }
    .action-buttons .btn:last-child {
        margin-right: 0;
    }
</style>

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

        <div class="card mb-4">
            <div class="card-header">
                <h3>새 일정 추가</h3>
            </div>
            <div class="card-body">
                <form id="addEventForm" action="/springaiTest/addEvent" method="post">
                    <div class="form-group mb-3">
                        <label for="title">일정 제목</label>
                        <input type="text" id="title" name="title" class="form-control" required>
                    </div>
                    <div class="form-group mb-3">
                        <label for="start">시작일</label>
                        <input type="date" id="start" name="start" class="form-control" value="${start}" required>
                    </div>
                    <div class="form-group mb-3">
                        <label for="end">종료일</label>
                        <input type="date" id="end" name="end" class="form-control" value="${end}" required>
                    </div>
                    <button type="submit" class="btn btn-primary">저장</button>
                    <a href="/springaiTest" class="btn btn-secondary">취소</a>
                </form>
            </div>
        </div>

        <!-- 시간표 관리 섹션 -->
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h4>상세 시간표</h4>
                <button type="button" class="btn btn-success btn-sm" data-toggle="modal" data-target="#addTimeBlockModal">
                    <i class="fas fa-plus"></i> 시간표 추가
                </button>
            </div>
            <div class="card-body">
                <div id="timeBlocksContainer">
                    <p class="text-muted">등록된 시간표가 없습니다.</p>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- TimeBlock 추가 모달 -->
<div class="modal fade" id="addTimeBlockModal" tabindex="-1" role="dialog" aria-labelledby="addTimeBlockModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="addTimeBlockModalLabel">시간표 추가</h5>
                <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
            </div>
            <form id="addTimeBlockForm">
                <div class="modal-body">
                    <!-- AJAX 오류 메시지를 표시할 공간 -->
                    <div id="add-error-message" class="alert alert-danger" style="display:none;"></div>

                    <div class="form-row">
                        <div class="form-group col-md-6">
                            <label for="addStartTime">시작 시간</label>
                            <input type="time" class="form-control" id="addStartTime" required>
                        </div>
                        <div class="form-group col-md-6">
                            <label for="addEndTime">종료 시간</label>
                            <input type="time" class="form-control" id="addEndTime" required>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="addActivity" class="form-label">활동</label>
                        <textarea class="form-control" id="addActivity" name="activity" rows="3" required></textarea>
                    </div>
                    <div class="mb-3">
                        <label for="addGoal" class="form-label">목표</label>
                        <textarea class="form-control" id="addGoal" name="goal" rows="3" required></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">취소</button>
                    <button type="submit" class="btn btn-primary">추가</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- TimeBlock 수정 모달 -->
<div class="modal fade" id="editTimeBlockModal" tabindex="-1" role="dialog" aria-labelledby="editTimeBlockModalLabel" aria-hidden="true">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="editTimeBlockModalLabel">시간표 수정</h5>
                <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
            </div>
            <form id="editTimeBlockForm">
                <div class="modal-body">
                    <!-- AJAX 오류 메시지를 표시할 공간 -->
                    <div id="edit-error-message" class="alert alert-danger" style="display:none;"></div>

                    <input type="hidden" id="editId" name="id">

                    <div class="form-row">
                        <div class="form-group col-md-6">
                            <label for="editStartTime">시작 시간</label>
                            <input type="time" class="form-control" id="editStartTime" required>
                        </div>
                        <div class="form-group col-md-6">
                            <label for="editEndTime">종료 시간</label>
                            <input type="time" class="form-control" id="editEndTime" required>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="editActivity" class="form-label">활동</label>
                        <textarea class="form-control" id="editActivity" name="activity" rows="3" required></textarea>
                    </div>
                    <div class="mb-3">
                        <label for="editGoal" class="form-label">목표</label>
                        <textarea class="form-control" id="editGoal" name="goal" rows="3" required></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">취소</button>
                    <button type="submit" class="btn btn-primary">수정</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    // 전역 변수로 시간표 데이터 관리
    let timeBlocks = [];
    let timeBlockIdCounter = 1;

    $(() => {
        // 모달이 열릴 때, 이전에 표시된 오류 메시지를 숨깁니다.
        $('#addTimeBlockModal').on('show.bs.modal', function () {
            $('#add-error-message').hide();
        });
        $('#editTimeBlockModal').on('show.bs.modal', function () {
            $('#edit-error-message').hide();
        });

        // 시간표 추가 폼 제출
        $('#addTimeBlockForm').submit(function(e) {
            e.preventDefault(); // 기본 폼 제출 방지

            const startTime = $('#addStartTime').val();
            const endTime = $('#addEndTime').val();
            const activity = $('#addActivity').val();
            const goal = $('#addGoal').val();

            if (!startTime || !endTime || !activity || !goal) {
                $('#add-error-message').text('모든 필드를 입력해주세요.').show();
                return;
            }

            // 시간 중복 검사
            if (isTimeOverlap(startTime, endTime, null)) {
                $('#add-error-message').text('기존 시간표와 겹치는 시간이 있습니다.').show();
                return;
            }

            // 새 시간표 객체 생성
            const newTimeBlock = {
                id: timeBlockIdCounter++,
                timeRange: startTime + '~' + endTime,
                activity: activity,
                goal: goal
            };

            timeBlocks.push(newTimeBlock);
            updateTimeBlocksDisplay();
            
            // 폼 초기화 및 모달 닫기
            this.reset();
            $('#addTimeBlockModal').modal('hide');
        });

        // 시간표 수정 폼 제출
        $('#editTimeBlockForm').submit(function(e) {
            e.preventDefault(); // 기본 폼 제출 방지

            const id = parseInt($('#editId').val());
            const startTime = $('#editStartTime').val();
            const endTime = $('#editEndTime').val();
            const activity = $('#editActivity').val();
            const goal = $('#editGoal').val();

            if (!startTime || !endTime || !activity || !goal) {
                $('#edit-error-message').text('모든 필드를 입력해주세요.').show();
                return;
            }

            // 시간 중복 검사 (자기 자신 제외)
            if (isTimeOverlap(startTime, endTime, id)) {
                $('#edit-error-message').text('기존 시간표와 겹치는 시간이 있습니다.').show();
                return;
            }

            // 시간표 수정
            const timeBlockIndex = timeBlocks.findIndex(tb => tb.id === id);
            if (timeBlockIndex !== -1) {
                timeBlocks[timeBlockIndex] = {
                    id: id,
                    timeRange: startTime + '~' + endTime,
                    activity: activity,
                    goal: goal
                };
                updateTimeBlocksDisplay();
                $('#editTimeBlockModal').modal('hide');
            }
        });

        // 메인 폼 제출 시 시간표 데이터를 hidden input으로 추가
        $('#addEventForm').submit(function(e) {
            // 시간표 데이터를 JSON으로 직렬화하여 hidden input에 추가
            const timeBlocksJson = JSON.stringify(timeBlocks);
            if ($('#timeBlocksData').length === 0) {
                $('<input>').attr({
                    type: 'hidden',
                    id: 'timeBlocksData',
                    name: 'timeBlocksData',
                    value: timeBlocksJson
                }).appendTo('#addEventForm');
            } else {
                $('#timeBlocksData').val(timeBlocksJson);
            }
        });
    });

    // 시간표 표시 업데이트
    function updateTimeBlocksDisplay() {
        const container = $('#timeBlocksContainer');
        
        if (timeBlocks.length === 0) {
            container.html('<p class="text-muted">등록된 시간표가 없습니다.</p>');
            return;
        }

        // 시간순으로 정렬
        const sortedTimeBlocks = [...timeBlocks].sort((a, b) => {
            const startTime1 = a.timeRange.split('~')[0];
            const startTime2 = b.timeRange.split('~')[0];
            return startTime1.localeCompare(startTime2);
        });

        let html = '<table class="table table-bordered table-striped">';
        html += '<thead><tr><th>시간</th><th>활동</th><th>목표</th><th>관리</th></tr></thead>';
        html += '<tbody>';
        
        sortedTimeBlocks.forEach(timeBlock => {
            html += '<tr>';
            html += '<td>' + timeBlock.timeRange + '</td>';
            html += '<td>' + timeBlock.activity + '</td>';
            html += '<td>' + timeBlock.goal + '</td>';
            html += '<td class="action-buttons">';
            html += '<button type="button" class="btn btn-warning btn-sm me-1" onclick="editTimeBlock(' + timeBlock.id + ')">';
            html += '<i class="fas fa-edit"></i> 수정</button>';
            html += '<button type="button" class="btn btn-danger btn-sm" onclick="deleteTimeBlock(' + timeBlock.id + ')">';
            html += '<i class="fas fa-trash"></i> 삭제</button>';
            html += '</td></tr>';
        });
        
        html += '</tbody></table>';
        container.html(html);
    }

    // 시간 중복 검사
    function isTimeOverlap(startTime, endTime, excludeId) {
        const start = parseTime(startTime);
        const end = parseTime(endTime);
        
        return timeBlocks.some(tb => {
            if (excludeId && tb.id === excludeId) return false;
            
            const existingStart = parseTime(tb.timeRange.split('~')[0]);
            const existingEnd = parseTime(tb.timeRange.split('~')[1]);
            
            return (start < existingEnd && end > existingStart);
        });
    }

    // 시간 파싱 (HH:MM 형식을 분으로 변환)
    function parseTime(timeStr) {
        const [hours, minutes] = timeStr.split(':').map(Number);
        return hours * 60 + minutes;
    }

    // TimeBlock 수정 함수
    function editTimeBlock(id) {
        const timeBlock = timeBlocks.find(tb => tb.id === id);
        if (!timeBlock) return;

        // 기존 데이터 채우기
        $('#editId').val(id);
        $('#editActivity').val(timeBlock.activity);
        $('#editGoal').val(timeBlock.goal);

        // timeRange 파싱하여 시작 및 종료 시간 설정
        if (timeBlock.timeRange && timeBlock.timeRange.includes('~')) {
            const times = timeBlock.timeRange.split('~');
            $('#editStartTime').val(times[0]);
            $('#editEndTime').val(times[1]);
        }

        $('#editTimeBlockModal').modal('show');
    }

    // TimeBlock 삭제 함수
    function deleteTimeBlock(id) {
        if (confirm('정말 삭제하시겠습니까?')) {
            timeBlocks = timeBlocks.filter(tb => tb.id !== id);
            updateTimeBlocksDisplay();
        }
    }
</script>
