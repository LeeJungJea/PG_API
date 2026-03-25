# 기본 이미지
FROM gradle:8.8.0-jdk17

# 빌드 파일 복사
COPY --chown=gradle:gradle . /app

# 작업 경로 설정
WORKDIR /app

# 빌드
RUN gradle clean build -x test

# 포트 지정
EXPOSE 8080

# 실행 (jar 또는 war 모두 대응하되 jar 우선)
CMD sh -c "java -Duser.timezone=Asia/Seoul -jar /app/build/libs/pg_api-0.0.1.jar || java -Duser.timezone=Asia/Seoul -jar /app/build/libs/pg_api-0.0.1.war"
