ThisBuild / scalaVersion := "3.4.2"
ThisBuild / organization := "course.qqbot"
ThisBuild / version := "0.1.0"

lazy val http4sVersion = "0.23.38"

lazy val root = (project in file("."))
  .settings(
    name := "qq-bot-digital-member-class-design",
    Compile / scalaSource := baseDirectory.value / "backend" / "src" / "main" / "scala",
    Test / scalaSource := baseDirectory.value / "backend" / "src" / "test" / "scala",
    Compile / run / mainClass := Some("qqbot.infrastructure.server.Main"),
    Compile / run / fork := true,
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect" % "3.5.7",
      "io.circe" %% "circe-core" % "0.14.10",
      "io.circe" %% "circe-generic" % "0.14.10",
      "io.circe" %% "circe-parser" % "0.14.10",
      "org.http4s" %% "http4s-ember-server" % http4sVersion,
      "org.http4s" %% "http4s-dsl" % http4sVersion,
      "org.http4s" %% "http4s-circe" % http4sVersion,
      "com.zaxxer" % "HikariCP" % "7.1.0",
      "org.postgresql" % "postgresql" % "42.7.14",
      "org.jsoup" % "jsoup" % "1.24.1",
      "org.slf4j" % "slf4j-simple" % "2.0.17",
      "org.scalameta" %% "munit" % "1.0.4" % Test
    )
  )
