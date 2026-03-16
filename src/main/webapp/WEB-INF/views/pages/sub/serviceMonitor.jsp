<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
<head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
    <meta name="description" content="">
    <meta name="author" content="">

    <title>A-FUNNEL Admin</title>

</head>
 <script type="text/javascript">
 $(document).ready(function(){
  $("#collapseUtilities_m").trigger("click");
 });
 </script>
<body>
<!-- Page Heading -->
<h1 class="h3 mb-4 text-gray-800" style="padding-left: 20px;">서비스 대기열</h1>

<div class="row" style="padding-left: 20px;">
    <div class="col-lg-6">
        <style>
            .card-body .funnel{position: relative;width: 245px;text-align: center;margin: 0 auto;}
            .card-body .funnel .bg{display: inline-block;}
            .card-body .funnel .bg1{position: absolute;top: 0;left: 50%;transform: translateX(-50%);}
            .card-body .funnel .bg2{position: absolute;top: 0;left: 50%;transform: translateX(-50%);}
            .card-body .funnel .line.top{position: absolute;width: 98px;height: 1px;background-color: #fff;top: 117px;left: 50%;transform: translateX(-50%);z-index:1;}
            .card-body .funnel .line.bottom{position: absolute;width: 98px;height: 1px;background-color: #fff;bottom: 117px;left: 50%;transform: translateX(-50%);}
            .card-body .funnel .gauge{position: absolute;width: 97px;height: 128px;background-color: transparent;bottom: 263px;left: 50%;transform: translateX(-50%);border-radius: 10px;overflow: hidden;}
            .card-body .funnel .gauge .now{position: absolute;width: 100%;bottom:0;left: 0;background-color: #4C64EA;font-size: 0;transition: all 1s ease;}
            .card-body .funnel.action .gauge .now{background-color: #7E30A1;}
            .card-body .funnel .apply{position: absolute;top:0;right: -35px;font-family: Noto Sans KR;font-size: 15px;font-weight: 700;line-height: 24px;text-align: left;color: #7F7F7F;}
            .card-body .funnel em{color: #4E73DF;font-style: normal;}
            .card-body .funnel.action em{color: #7E30A1;}
            .card-body .clock {font-family: Noto Sans KR;font-size: 50px;font-weight: 300;line-height: 24px;text-align: center;margin: 20px 0;color: #4E73DF;}
        </style>
        <div class="card shadow mb-4">
            <div class="card-header py-3">
                <h6 class="m-0 font-weight-bold text-primary">"11월 11일 선착순 이벤트" 응모 대기열 현황</h6>
            </div>
            <div class="card-body">
                <div class="funnel">
                    <span class="line top"></span>
                    <img class="bg" src="/img/bg_funnel_layer1.png" />
                    <img class="bg1" src="/img/bg_funnel_layer2.png" />
                    <img class="bg2" src="/img/bg_funnel_layer3.png" />
                    <span class="line bottom"></span>
                    <!-- 현재 퍼센트-->
                    <div class="gauge">
                        <span class="now" style="height: 50%">50%</span>
                    </div>
                    <!-- //현재 퍼센트-->
                    <!-- 접속 인원-->
                    <c:set var="totalCount" value="0" />
                    <c:forEach var="action" items="${actionList}">
                        <c:set var="totalCount" value="${totalCount + action.act_limit_cnt}" />
                    </c:forEach>
                    <div class="apply">
                        <em id="applier">${totalCount}</em>명
                    </div>
                    <!-- //접속 인원-->
                </div>
                <div class="clock" id="clock">00 : 00 : 00</div>
                <script>
                    function updateClock() {
                        var now = new Date();
                        var hours = ("0" + now.getHours()).slice(-2);
                        var minutes = ("0" + now.getMinutes()).slice(-2);
                        var seconds = ("0" + now.getSeconds()).slice(-2);
                        document.getElementById('clock').textContent = hours + " : " + minutes + " : " + seconds;
                    }

                    setInterval(updateClock, 1000); // Update every second
                    updateClock(); // Initial call to display clock immediately
                </script>
            </div>
        </div>
    </div>
    <div class="col-lg-4">
        <div class="card shadow mb-4">
            <div class="card-header py-3">
                <h6 class="m-0 font-weight-bold">"11월 11일 선착순 이벤트" 응모 대기열 현황 ACT1</h6>
            </div>
            <div class="card-body">
                <div class="funnel action">
                    <span class="line top"></span>
                    <img class="bg" src="/img/bg_funnel_layer1.png" />
                    <img class="bg1" src="/img/bg_funnel_layer2.png" />
                    <img class="bg2" src="/img/bg_funnel_layer3.png" />
                    <span class="line bottom"></span>
                    <!-- 현재 퍼센트-->
                    <div class="gauge">
                        <span class="now" style="height: 50%">50%</span>
                    </div>
                    <!-- //현재 퍼센트-->
                    <!-- 접속 인원-->
                    <c:set var="totalCount" value="0" />
                    <c:forEach var="action" items="${actionList}">
                        <c:set var="totalCount" value="${totalCount + action.act_limit_cnt}" />
                    </c:forEach>
                    <div class="apply">
                        <em id="applier">${totalCount}</em>명
                    </div>
                    <!-- //접속 인원-->
                </div>
            </div>
        </div>
    </div>
</div>
</div>
</body>    