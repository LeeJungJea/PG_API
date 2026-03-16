<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
 <head>
     <meta charset="utf-8">
     <meta http-equiv="X-UA-Compatible" content="IE=edge">
     <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">
     <meta name="description" content="">
     <meta name="author" content="">

     <title>A-FUNNEL Admin</title>

 </head>

<body>
   <!-- Begin Page Content -->
<div class="container-fluid">

    <!-- Page Heading -->
    <h1 class="h3 mb-2 text-gray-800">액션 관리</h1>


    <div class="container">

        <div class="card o-hidden border-0 shadow-lg my-5">
            <div class="card-body p-0">
                <!-- Nested Row within Card Body -->
                <div class="row">

                    <div class="col-lg">
                        <div class="p-5">
                            <form class="user" id="form_act_det" method="post">
                                <div class="form-group row">
                                    <div class="col-sm-6 mb-3 mb-sm-0">
                                        서비스ID  <input type="text" class="form-control" id="ser_id" name="ser_id" value="${actionDetail[0].ser_id}"
                                            placeholder="${actionDetail[0].ser_id}" >
                                    </div>
                                    <div class="col-sm-6">
                                        액션ID
                                        <input type="text" class="form-control" id="act_id" name="act_id" value="${actionDetail[0].act_id}"
                                            placeholder="${actionDetail[0].act_id}" >
                                    </div>
                                </div>
                                <div class="form-group">
                                    액션명
                                    <input type="text" class="form-control" id="act_nm" name="act_nm"
                                        placeholder="${actionDetail[0].act_nm}" >
                                </div>
                                <div class="form-group row">
                                    <div class="col-sm-6 mb-3 mb-sm-0">
                                        시작일시
                                        <input type="text" class="form-control"
                                            id="std_tm_disp" placeholder="${actionDetail[0].std_dd_disp} ${actionDetail[0].std_tm_disp}" name="std_tm_disp" >
                                    </div>
                                    <div class="col-sm-6">
                                        종료일시
                                        <input type="text" class="form-control"
                                            id="end_tm_disp" placeholder="${actionDetail[0].end_dd_disp} ${actionDetail[0].end_tm_disp}" name="end_tm_disp"  >
                                    </div>
                                </div>
                                <div class="form-group row">
                                    <div class="col-sm-6 mb-3 mb-sm-0">
                                        제한 카운트
                                        <input type="text" class="form-control"
                                            name="act_limit_cnt" id="act_limit_cnt" value="${actionDetail[0].act_limit_cnt}" placeholder="${actionDetail[0].act_limit_cnt}">
                                    </div>
                                    <div class="col-sm-6">
                                        참여 카운트
                                        <input type="text" class="form-control"
                                            name="act_join_cnt" id="act_join_cnt" value="${actionDetail[0].act_join_cnt}" placeholder="${actionDetail[0].act_join_cnt}">
                                    </div>
                                </div>
                                <div class="form-group">
                                    상태
                                     <select class="form-control" name="sel_status">
                                         <option value="Y">정상</option>
                                         <option value="N">종료</option>
                                         <option value="P">중단</option>
                                     </select>
                                </div>
                                <a href="javascript:void(0);" class="btn btn-primary btn-user btn-block" onclick="javascript:actionRegister();">
                                    저장
                                </a>
                                <hr>
                            </form>
                            <hr>

                        </div>
                    </div>
                </div>
            </div>
        </div>

    </div>
</div>
</body>

 <script type="text/javascript">
 $(document).ready(function(){
     $("#collapseUtilities_a").trigger("click");
     $("select[name=sel_status] option[value=${actionDetail[0].act_status}]").prop("selected", true);
 });
 function actionRegister(){
    //alert( $("#form_act_det").serialize()); return false;
    if(!confirm("저장 하시겠습니까?")) return false;
    $("#form_act_det").attr("action", "/actionModify");
    $("#form_act_det").submit();
 }
 </script>