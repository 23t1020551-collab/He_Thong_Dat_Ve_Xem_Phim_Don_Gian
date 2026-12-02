# Dockerfile: dong goi ung dung thanh anh Docker de chay tren Render
# (hoac bat ky host Docker nao). Can file WAR da build san:
# trong NetBeans bam Clean and Build -> file dist/He_Thong_Dat_Ve_Xem_Phim.war.
FROM tomcat:10.1-jdk21

# Xoa cac ung dung mac dinh cua Tomcat.
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy WAR cua minh lam ung dung goc (ROOT): mo link la vao thang trang web,
# khong can them /He_Thong_Dat_Ve_Xem_Phim.
COPY dist/He_Thong_Dat_Ve_Xem_Phim.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
