<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    /* 버튼이 포함된 셀의 줄바꿈 방지 */
    .action-buttons {
        white-space: nowrap;
    }
</style>

<div class="col-10">
    <div class="container mt-4">
        <%-- 오류 메시지 표시 (페이지 리로드 시) --%>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    ${errorMessage}
                <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                    <span aria-hidden="true">&times;</span>
                </button>
            </div>
        </c:if>

        <%-- StudyPlan이 존재할 경우에만 전체 카드 표시 --%>
        <c:if test="${not empty studyPlan}">
            <div class="card mb-4">
                <div class="card-header">
                    <h3>'${studyPlan.title}' 상세 및 수정</h3>
                </div>
                <div class="card-body">
                    <form id="update-form" action="/springaiTest/update" method="post">
                        <input type="hidden" name="id" value="${studyPlan.id}">
                        <div class="form-group">
                            <label for="event-title">일정 제목</label>
                            <input type="text" id="event-title" name="title" class="form-control" value="${studyPlan.title}">
                        </div>

                        <!-- 시작일자 및 종료일자 추가 -->
                        <div class="form-group">
                            <label for="start-date">시작일자</label>
                            <input type="date" id="start-date" name="start" class="form-control" value="${studyPlan.start}">
                        </div>
                        <div class="form-group">
                            <label for="end-date">종료일자</label>
                            <input type="date" id="end-date" name="end" class="form-control" value="${studyPlan.end}">
                        </div>

                        <button type="submit" class="btn btn-primary">수정</button>
                        <a id="delete-btn" href="/springaiTest/delete?id=${studyPlan.id}" class="btn btn-danger">삭제</a>
                        <a href="/springaiTest" class="btn btn-secondary">목록으로</a>
                    </form>
                </div>
            </div>

            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h4>상세 시간표</h4>
                    <button type="button" class="btn btn-success btn-sm" data-toggle="modal" data-target="#addTimeBlockModal">
                        <i class="fas fa-plus"></i> 시간표 추가
                    </button>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${not empty studyPlan.timeBlocks}">
                            <table class="table table-bordered table-striped">
                                <thead>
                                <tr>
                                    <th>시간</th>
                                    <th>활동</th>
                                    <th>목표</th>
                                    <th>관리</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="timeBlock" items="${studyPlan.timeBlocks}">
                                    <tr>
                                        <td>${timeBlock.timeRange}</td>
                                        <td>${timeBlock.activity}</td>
                                        <td>${timeBlock.goal}</td>
                                        <td class="action-buttons">
                                            <button type="button" class="btn btn-warning btn-sm me-1"
                                                    onclick="editTimeBlock(${timeBlock.id}, '${timeBlock.timeRange}', '${timeBlock.activity}', '${timeBlock.goal}')">
                                                <i class="fas fa-edit"></i> 수정
                                            </button>
                                            <a href="/springaiTest/deleteTimeBlock?id=${timeBlock.id}&studyPlanId=${studyPlan.id}"
                                               class="btn btn-danger btn-sm"
                                               onclick="return confirm('정말 삭제하시겠습니까?')">
                                                <i class="fas fa-trash"></i> 삭제
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted">등록된 시간표가 없습니다.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:if>

        <%-- StudyPlan이 없을 경우 메시지 표시 --%>
        <c:if test="${empty studyPlan}">
            <div class="alert alert-warning" role="alert">
                요청하신 ID에 해당하는 스터디 계획을 찾을 수 없습니다.
            </div>
            <a href="/springaiTest" class="btn btn-primary">목록으로 돌아가기</a>
        </c:if>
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
            <form id="addTimeBlockForm" action="/springaiTest/addTimeBlock" method="post">
                <div class="modal-body">
                    <%-- AJAX 오류 메시지를 표시할 공간 --%>
                    <div id="add-error-message" class="alert alert-danger" style="display:none;"></div>

                    <input type="hidden" name="studyPlanId" value="${studyPlan.id}">
                    <input type="hidden" id="addTimeRangeHidden" name="timeRange">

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
            <form id="editTimeBlockForm" action="/springaiTest/updateTimeBlock" method="post">
                <div class="modal-body">
                    <%-- AJAX 오류 메시지를 표시할 공간 --%>
                    <div id="edit-error-message" class="alert alert-danger" style="display:none;"></div>

                    <input type="hidden" id="editId" name="id">
                    <input type="hidden" name="studyPlanId" value="${studyPlan.id}">
                    <input type="hidden" id="editTimeRangeHidden" name="timeRange">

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
    $(() => {
        // 수정 form이 제출될 때 알림창 표시
        $('#update-form').submit(() => {
            alert('수정하였습니다.');
        });

        // 삭제 버튼을 클릭할 때 알림창 표시
        $('#delete-btn').click(() => {
            alert('삭제하였습니다.');
        });

        // 모달이 열릴 때, 이전에 표시된 오류 메시지를 숨깁니다.
        $('#addTimeBlockModal').on('show.bs.modal', function () {
            $('#add-error-message').hide();
        });
        $('#editTimeBlockModal').on('show.bs.modal', function () {
            $('#edit-error-message').hide();
        });

        // 시간표 추가 폼 AJAX 제출
        $('#addTimeBlockForm').submit(function(e) {
            e.preventDefault(); // 기본 폼 제출 방지

            const startTime = $('#addStartTime').val();
            const endTime = $('#addEndTime').val();
            if (startTime && endTime) {
                $('#addTimeRangeHidden').val(startTime + '~' + endTime);
            }

            const form = $(this);
            $.ajax({
                type: "POST",
                url: form.attr('action'),
                data: form.serialize(),
                success: function(response) {
                    location.reload(); // 성공 시 페이지 새로고침
                },
                error: function(xhr) {
                    const errorMessage = xhr.responseJSON.message;
                    $('#add-error-message').text(errorMessage).show();
                }
            });
        });

        // 시간표 수정 폼 AJAX 제출
        $('#editTimeBlockForm').submit(function(e) {
            e.preventDefault(); // 기본 폼 제출 방지

            const startTime = $('#editStartTime').val();
            const endTime = $('#editEndTime').val();
            if (startTime && endTime) {
                $('#editTimeRangeHidden').val(startTime + '~' + endTime);
            }

            const form = $(this);
            $.ajax({
                type: "POST",
                url: form.attr('action'),
                data: form.serialize(),
                success: function(response) {
                    location.reload(); // 성공 시 페이지 새로고침
                },
                error: function(xhr) {
                    const errorMessage = xhr.responseJSON.message;
                    $('#edit-error-message').text(errorMessage).show();
                }
            });
        });
    });

    // TimeBlock 수정 함수
    function editTimeBlock(id, timeRange, activity, goal) {
        // 기존 데이터 채우기
        document.getElementById('editId').value = id;
        document.getElementById('editActivity').value = activity;
        document.getElementById('editGoal').value = goal;

        // timeRange 파싱하여 시작 및 종료 시간 설정 (예: "09:00~11:00")
        if (timeRange && timeRange.includes('~')) {
            const times = timeRange.split('~');
            document.getElementById('editStartTime').value = times[0];
            document.getElementById('editEndTime').value = times[1];
        }

        // Bootstrap 4 modal 표시
        $('#editTimeBlockModal').modal('show');
    }
</script>
