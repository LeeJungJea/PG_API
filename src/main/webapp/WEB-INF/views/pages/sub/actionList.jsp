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
 <style>
  .skyblue_btn:hover {
    background-color: #E0E0E0;
  }
 </style>
 <script type="text/javascript">
 $(document).ready(function(){
  $("#collapseUtilities_a").trigger("click");
 });

 function goView(ser_id, act_id){
 //alert(ser_id);
 //alert(act_id);
    $("#param_ser_id").val(ser_id);
    $("#param_act_id").val(act_id);
    $("#form_act").attr("action", "/actionDetail");
    $("#form_act").submit();
 }
 </script>
<body>

<form method="post" id="form_act" name="form_act">
    <input type="hidden" name="param_ser_id" id="param_ser_id" value=""/>
    <input type="hidden" name="param_act_id" id="param_act_id" value=""/>
</form>
                <!-- Begin Page Content -->
                <div class="container-fluid">

                    <!-- Page Heading -->
                    <h1 class="h3 mb-2 text-gray-800">액션 목록</h1>

                    <!-- DataTales Example -->
                    <div class="card shadow mb-4">
                        <div class="card-header py-3">
                            <h6 class="m-0 font-weight-bold text-primary"></h6>
                        </div>
                        <div class="card-body">
                            <div class="table-responsive">
                            ${param1}
                                <table class="table table-bordered" id="dataTable" width="100%" cellspacing="0">
                                    <thead>
                                        <tr>
                                            <th>서비스ID</th>
                                            <th>액션ID</th>
                                            <th>액션명</th>
                                            <th>시작일자</th>
                                            <th>시작일시</th>
                                            <th>종료일자</th>
                                            <th>종료일시</th>
                                            <th>제한카운트</th>
                                            <th>참여카운트</th>
                                            <th>상태</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="actionList" items="${actionList}" varStatus="status">
                                            <tr onclick="javascript:goView('${actionList.ser_id}','${actionList.act_id}')" class='skyblue_btn' >
                                                <td>${actionList.ser_id}</td>
                                                <td>${actionList.act_id}</td>
                                                <td>${actionList.act_nm}</td>
                                                <td>${actionList.std_dd_disp}</td>
                                                <td>${actionList.std_tm_disp}</td>
                                                <td>${actionList.end_dd_disp}</td>
                                                <td>${actionList.end_tm_disp}</td>
                                                <td>${actionList.act_limit_cnt}</td>
                                                <td>${actionList.act_join_cnt}</td>
                                                <td>${actionList.act_status_nm}</td>
                                            </tr>
                                            </tr>
                                    	</c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                </div>
                <!-- /.container-fluid -->

            </div>
            <!-- End of Main Content -->
</body>