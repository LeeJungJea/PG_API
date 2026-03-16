<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge ,chrome=1">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=yes">
<title>A-FUNNEL Admin</title>
<!-- Custom fonts for this template-->
    <link href="css/all.min.css" rel="stylesheet" type="text/css">
    <link href="https://fonts.googleapis.com/css?family=Nunito:200,200i,300,300i,400,400i,600,600i,700,700i,800,800i,900,900i"
        rel="stylesheet">
        
         <!-- Custom styles for this template-->
    <link href="css/sb-admin-2.css" rel="stylesheet">
</head>
<style type="text/css">
@import url(http://fonts.googleapis.com/earlyaccess/notosanskr.css);
.login {display: flex;justify-content: center;align-items: center;height: 100vh;}
.login .login-box {
    background-color: #fff;
    border-radius: 20px;
    overflow: hidden;
    width: calc(1080/1920 * 100vw);
    max-width: 1160px;
    min-width: 800px;
    height: 80vh;
    display: flex;
    justify-content: space-between;
    align-items: center;
}
.login .login-box .image-box {
    width: 40%;
    height: 101%;
    background: url(img/bg_login.png) 0 0 no-repeat;
    background-size: auto 100%;
    overflow: hidden;
    display: flex;
    justify-content: center;
    align-items: center;
}
.login .login-box .image-box .title {
    width: 80%;
    text-align: left;
    font-family: Noto Sans KR;
    font-size: 40px;
    font-weight: 900;
    line-height: 64px;
    color: #fff;
}
.login .login-box .input-box {
    width: 70%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
}
.login .login-box .input-box .inner_wrap {
    width: calc(360/680*100%)
}
.login .login-box .input-box .heading {
    font-family: Noto Sans KR;
    font-size: 24px;
    font-weight: 700;
    line-height: 34.75px;
    text-align: left;
    color: rgba(0, 0, 0, 1);
    margin-bottom: 5vh;
}
.login .login-box .input-box .form-control {
    height: 40px;
    border-radius: 10px;
    border: 1px solid rgba(0, 0, 0, 0.2);
    font-family: Noto Sans KR;
    font-size: 14px;
    font-weight: 400;
    line-height: 24px;
    text-align: left;
    color: rgba(0, 0, 0, 0.2);
    padding-left: 40px;
    padding-right: 20px;
}
.login .login-box .input-box .form-control::placeholder {
    font-family: Noto Sans KR;
    font-size: 14px;
    font-weight: 400;
    line-height: 24px;
    text-align: left;
    color: rgba(0, 0, 0, 0.2);
}
.login .login-box .input-box #id {
    background: url(img/bg_id.png) 16px 12px no-repeat;
    background-size: 16px auto;
}
.login .login-box .input-box #pwd {
    background: url(img/bg_pw.png) 16px 12px no-repeat;
    background-size: 16px auto;
}
.login .login-box .input-box .btn-primary {
    height: 40px;
    border-radius: 10px;
    background: rgba(0, 0, 0, 1);
    font-family: Noto Sans KR;
    font-size: 16px;
    font-weight: 400;
    line-height: 24px;
    text-align: center;
    color: #fff;
    border: none;
}
.login .login-box .input-box .btn-primary:hover {
    background: rgba(0, 116, 255, 1);
}
.login .login-box .input-box .copyright {
    font-family: Noto Sans KR;
    font-size: 10px;
    font-weight: 400;
    line-height: 20px;
    text-align: center;
    color: rgba(0, 0, 0, 0.5);
    margin-top: 11vh;
}
/* 화면 너비가 800픽셀 이하일 때 적용되는 스타일 */
@media (max-width: 800px) {
    .login {
        display: block; /* display: flex 해제 */
        height: auto;
    }
    .login .login-box {
        display: block;
        width: 100%; /* 800px 이하일 때 너비를 100%로 설정 */
        min-width: auto; /* 최소 너비 해제 */
        height: auto; /* 높이를 자동으로 설정 */
        margin: 50px auto;
    }

    .login .login-box .image-box {
        width: 100%; /* 이미지 박스도 100%로 설정 */
        height: auto;
        background-size: cover; /* 백그라운드 이미지를 전체 영역에 맞춤 */
    }

    .login .login-box .input-box {
        width: 100%;
        padding: 20px;
    }

    .login .login-box .input-box .inner_wrap {
        width: 100%; /* 입력 박스 너비 100% */
    }

    .login .login-box .input-box .copyright {
        font-size: 10px;
    }
}
</style>
<body class="bg-gradient-primary">
<div class="container login">
    <div class="login-box">
        <div class="image-box">
            <h1 class="title">NETFUNNEL ADMIN</h1>
        </div>
        <div class="input-box">
            <div class="inner_wrap">
                <h2 class="heading">로그인</h2>
                <form class="user" method="get" action="/home">
                    <div class="form-group">
                        <input type="text" class="form-control"
                            id="id" name="id" placeholder="아이디">
                    </div>
                    <div class="form-group">
                        <input type="password" class="form-control"
                            id="pwd" name="pwd" placeholder="패스워드">
                    </div>
                    <label>${message}</label>
                    <input type="submit" class="btn btn-primary btn-block" value="로그인">
                </form>
                <p class="copyright">
                    본 시스템은 CJ그룹 임직원에 한하여 사용하실 수 있습니다.<br />
                    불법적인 접근 및 사용시 관련 법규에 의해 처벌될 수 있습니다.<br />
                    <!--The system is available for use by CJ Group employees only.<br />
                    Unauthorized access and use may result in penalties under applicable laws.<br />-->
                    COPYRIGHT(C) ALL RIGHTS RESERVED
                </p>
            </div>
        </div>
    </div>
</div>
            <!-- Bootstrap core JavaScript-->
    <script src="jquery/jquery.min.js"></script>
    <script src="js/bootstrap.bundle.min.js"></script>

    <!-- Core plugin JavaScript-->
    <script src="jquery/jquery.easing.min.js"></script>

    <!-- Custom scripts for all pages-->
    <script src="js/sb-admin-2.min.js"></script>

    <!-- Page level plugins -->
    <script src="js/Chart.min.js"></script>

    <!-- Page level custom scripts -->
    <script src="js/chart-area-demo.js"></script>
    <script src="js/chart-pie-demo.js"></script>
</body>
