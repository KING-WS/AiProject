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
                        <button type="submit" class="btn btn-primary">수정</button>
                        <a id="delete-btn" href="/springaiTest/delete?id=${studyPlan.id}" class="btn btn-danger">삭제</a>
                        <a href="/springaiTest" class="btn btn-secondary">목록으로</a>
                    </form>
                </div>
            </div>

            <div class="card">
                <div class="card-header">
                    <h4>상세 시간표</h4>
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
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="timeBlock" items="${studyPlan.timeBlocks}">
                                    <tr>
                                        <td>${timeBlock.timeRange}</td>
                                        <td>${timeBlock.activity}</td>
                                        <td>${timeBlock.goal}</td>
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
</script>
