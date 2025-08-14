package controllers

import play.api.libs.json._
import play.api.mvc._
import play.api.Logging
import dao._

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Success, Failure}

@Singleton
class HealthController @Inject()(
                                  val controllerComponents: ControllerComponents,
                                  produtorDAO: ProdutorRuralDAO
                                )(implicit ec: ExecutionContext) extends BaseController with Logging {

  def health = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Health check solicitado")

    // Teste simples de conectividade com banco
    produtorDAO.list().map { _ =>
      Ok(Json.obj(
        "status" -> "UP",
        "timestamp" -> java.time.LocalDateTime.now().toString,
        "database" -> "connected",
        "version" -> "1.0.0"
      ))
    }.recover {
      case ex =>
        logger.error("Health check falhou", ex)
        ServiceUnavailable(Json.obj(
          "status" -> "DOWN",
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "database" -> "disconnected",
          "error" -> ex.getMessage
        ))
    }
  }
}