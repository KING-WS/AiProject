<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="col-10">
    <div class="container mt-4">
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
                                        <td>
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
            <form action="/springaiTest/addTimeBlock" method="post">
                <div class="modal-body">
                    <input type="hidden" name="studyPlanId" value="${studyPlan.id}">
                    <div class="mb-3">
                        <label for="addTimeRange" class="form-label">시간</label>
                        <input type="text" class="form-control" id="addTimeRange" name="timeRange" 
                               placeholder="예: 09:00~11:00" required>
                    </div>
                    <div class="mb-3">
                        <label for="addActivity" class="form-label">활동</label>
                        <input type="text" class="form-control" id="addActivity" name="activity" 
                               placeholder="예: 미분 개념 복습" required>
                    </div>
                    <div class="mb-3">
                        <label for="addGoal" class="form-label">목표</label>
                        <input type="text" class="form-control" id="addGoal" name="goal" 
                               placeholder="예: 미분의 원리 이해" required>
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
            <form action="/springaiTest/updateTimeBlock" method="post">
                <div class="modal-body">
                    <input type="hidden" id="editId" name="id">
                    <input type="hidden" name="studyPlanId" value="${studyPlan.id}">
                    <div class="mb-3">
                        <label for="editTimeRange" class="form-label">시간</label>
                        <input type="text" class="form-control" id="editTimeRange" name="timeRange" required>
                    </div>
                    <div class="mb-3">
                        <label for="editActivity" class="form-label">활동</label>
                        <input type="text" class="form-control" id="editActivity" name="activity" required>
                    </div>
                    <div class="mb-3">
                        <label for="editGoal" class="form-label">목표</label>
                        <input type="text" class="form-control" id="editGoal" name="goal" required>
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
    });

    // TimeBlock 수정 함수
    function editTimeBlock(id, timeRange, activity, goal) {
        document.getElementById('editId').value = id;
        document.getElementById('editTimeRange').value = timeRange;
        document.getElementById('editActivity').value = activity;
        document.getElementById('editGoal').value = goal;
        
        // Bootstrap 4 modal 표시
        $('#editTimeBlockModal').modal('show');
    }
</script>
