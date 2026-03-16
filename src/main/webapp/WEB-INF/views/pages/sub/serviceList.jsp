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
 </script>
<body>
                <!-- Begin Page Content -->
                <div class="container-fluid">

                    <!-- Page Heading -->
                    <h1 class="h3 mb-2 text-gray-800">서비스 목록</h1>


                    <!-- DataTales Example -->
                    <div class="card shadow mb-4">
                        <div class="card-header py-3">
                        </div>
                        <div class="card-body">
                            <div class="table-responsive">
                                <table class="table table-bordered" id="dataTable" width="100%" cellspacing="0">
                                    <thead>
                                        <tr>
                                            <th>PRD_ID</th>
                                            <th>서비스ID</th>
                                            <th>서비스명</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="serviceList" items="${serviceList}" varStatus="status" >
                                            <tr class="skyblue_btn">
                                                <td>${serviceList.prd_id}</td>
                                                <td>${serviceList.ser_iid}</td>
                                                <td>${serviceList.ser_nm}</td>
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