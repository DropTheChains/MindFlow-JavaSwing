@echo off
setlocal
set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_OPTS=-Xmx1024m
java %MAVEN_OPTS% -classpath "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
endlocal
