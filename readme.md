프로젝트 소개
---
더조은컴퓨터학원 구로캠퍼스 풀스택 과정의 파이널 프로젝트로 수행한 웹페이지 개발프로젝트입니다.

병원홈페이지를 목표로 개발하였으며 병원 위치, 의료진 검색, 로그인, 커뮤니티 등의 기능을 구현하였습니다.

---
이용한 개발환경
---
코드작성: IntelliJ, JAVA17

프론트엔드: HTML, Bootstrap5, FontAwesome

백엔드: SpringBoot 3.3, Mysql, Oauth2.0

서버환경: ngrok

사용 API: kakao 지도

---
개발기간
---
2025-06-30 ~ 2025-08-07

---
작동환경 설정방법
---
message_en.properties,
message_ko.properties = password.reset.mail.body부분에
a href를 localhost에서 ngork로 생성된 주소 입력

ChatController.java = 진료과 목록에 String baseUrl를 localhost에서 ngork로 생성된 주소 입력

chat.html = const res = await fetch("로컬주소")로 구성된 부분을 ngork로 생성된 주소 입력

application.properties = 각 구글과 카카오 api 콜백 주소를 ngork로 생성된 주소 입력

room.html = link.href 로컬주소로 된 부분 ngork로 생성된 주소 입력

https://cordcat.tistory.com/105
위 방법 따라서 토큰 배정 받고 파일 다운로드 후

인텔리제이의 콘솔창으로 명령어 입력후 생성된 주소를 입력 할 것

로그인이나 지도 및 주소지 관련 api 사용시
https://console.cloud.google.com/

https://developers.kakao.com/

https://www.tiny.cloud/
콜백 주소를 변경 해 줄 것

main > java > THE_JEONG > Hospital > HospitalApplication.java 실행
