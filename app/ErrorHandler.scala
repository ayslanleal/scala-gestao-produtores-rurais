import javax.inject._
import play.api._
import play.api.http.DefaultHttpErrorHandler
import play.api.http.Status._
import play.api.libs.json._
import play.api.mvc._
import play.api.mvc.Results._
import play.api.routing.Router

import scala.concurrent._

/**
 * Error Handler global para capturar erros não tratados
 */
@Singleton
class ErrorHandler @Inject()(
                              env: Environment,
                              config: Configuration,
                              sourceMapper: OptionalSourceMapper,
                              router: Provider[Router]
                            ) extends DefaultHttpErrorHandler(env, config, sourceMapper, router) with Logging {

  override def onProdServerError(request: RequestHeader, exception: UsefulException): Future[Result] = {
    logger.error(s"Erro interno no servidor: ${request.method} ${request.uri}", exception)

    Future.successful(
      InternalServerError(Json.obj(
        "error" -> "internal_server_error",
        "message" -> "Erro interno do servidor",
        "timestamp" -> java.time.LocalDateTime.now().toString,
        "path" -> request.uri
      ))
    )
  }

  override def onClientError(request: RequestHeader, statusCode: Int, message: String): Future[Result] = {
    logger.warn(s"Erro do cliente: ${request.method} ${request.uri} - Status: $statusCode - $message")

    val errorResponse = statusCode match {
      case NOT_FOUND =>
        Json.obj(
          "error" -> "not_found",
          "message" -> "Recurso não encontrado",
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
      case BAD_REQUEST =>
        Json.obj(
          "error" -> "bad_request",
          "message" -> "Requisição inválida",
          "details" -> message,
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
      case UNAUTHORIZED =>
        Json.obj(
          "error" -> "unauthorized",
          "message" -> "Não autorizado",
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
      case FORBIDDEN =>
        Json.obj(
          "error" -> "forbidden",
          "message" -> "Acesso negado",
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
      case REQUEST_ENTITY_TOO_LARGE =>
        Json.obj(
          "error" -> "payload_too_large",
          "message" -> "Payload muito grande",
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
      case _ =>
        Json.obj(
          "error" -> "client_error",
          "message" -> message,
          "timestamp" -> java.time.LocalDateTime.now().toString,
          "path" -> request.uri
        )
    }

    Future.successful(Status(statusCode)(errorResponse))
  }

  override protected def onDevServerError(request: RequestHeader, exception: UsefulException): Future[Result] = {
    // Em desenvolvimento, mostrar detalhes do erro
    logger.error(s"Erro em desenvolvimento: ${request.method} ${request.uri}", exception)

    Future.successful(
      InternalServerError(Json.obj(
        "error" -> "internal_server_error",
        "message" -> exception.getMessage,
        "cause" -> exception.getCause.toString,
        "timestamp" -> java.time.LocalDateTime.now().toString,
        "path" -> request.uri,
        "stackTrace" -> exception.getStackTrace.take(10).map(_.toString)
      ))
    )
  }
}