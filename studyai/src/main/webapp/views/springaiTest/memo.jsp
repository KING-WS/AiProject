<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="col-10">
    <div class="container mt-4">
        <div class="card">
            <div class="card-header">
                <h3>일정 상세 및 수정</h3>
            </div>
            <div class="card-body">
                <form id="update-form" action="/springaiTest/update" method="post">
                    <!-- 수정 요청 시 id 값을 보내기 위한 hidden input -->
                    <input type="hidden" name="id" value="${param.id}">
                    <div class="form-group">
                        <label for="event-title">일정 제목</label>
                        <!-- param.title을 value로 설정하여 기존 제목을 표시 -->
                        <input type="text" id="event-title" name="title" class="form-control" value="${param.title}">
                    </div>
                    <button type="submit" class="btn btn-primary">수정</button>
                    <!-- 삭제는 GET 방식으로 id만 전달 -->
                    <a id="delete-btn" href="/springaiTest/delete?id=${param.id}" class="btn btn-danger">삭제</a>
                    <a href="/springaiTest" class="btn btn-secondary">목록으로</a>
                </form>
            </div>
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
</script>
