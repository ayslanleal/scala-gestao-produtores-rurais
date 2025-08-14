package controllers

import dao._
import models._
import play.api._
import play.api.libs.json._
import play.api.mvc._

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class SafraController @Inject()(
                                 val controllerComponents: ControllerComponents,
                                 safraDAO: SafraDAO
                               )(implicit ec: ExecutionContext) extends BaseController with Logging {

  // GET /api/safras
  def list = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Listando safras")
    safraDAO.list().map { safras =>
      Ok(Json.toJson(safras))
    }.recover {
      case ex =>
        logger.error("Erro ao listar safras", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/safras/:id
  def get(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Buscando safra ID: $id")
    safraDAO.findById(id).map {
      case Some(safra) => Ok(Json.toJson(safra))
      case None =>
        logger.warn(s"Safra não encontrada: $id")
        NotFound(Json.obj("message" -> "Safra não encontrada"))
    }.recover {
      case ex =>
        logger.error(s"Erro ao buscar safra $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/safras/ativas
  def listActive = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Listando safras ativas")
    safraDAO.findActive().map { safras =>
      Ok(Json.toJson(safras))
    }.recover {
      case ex =>
        logger.error("Erro ao listar safras ativas", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // POST /api/safras
  def create = Action(parse.json).async { implicit request =>
    logger.info("Criando nova safra")
    request.body.validate[Safra].fold(
      errors => {
        logger.warn(s"Dados inválidos para criação de safra: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      safra => {
        safraDAO.create(safra).map { createdSafra =>
          logger.info(s"Safra criada com sucesso: ID ${createdSafra.id}")
          Created(Json.toJson(createdSafra))
        }.recover {
          case ex =>
            logger.error("Erro ao criar safra", ex)
            InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
        }
      }
    )
  }

  // PUT /api/safras/:id
  def update(id: Long) = Action(parse.json).async { implicit request =>
    logger.info(s"Atualizando safra ID: $id")
    request.body.validate[Safra].fold(
      errors => {
        logger.warn(s"Dados inválidos para atualização de safra: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      safra => {
        safraDAO.update(id, safra).map {
          case Some(updatedSafra) =>
            logger.info(s"Safra atualizada: ID $id")
            Ok(Json.toJson(updatedSafra))
          case None =>
            logger.warn(s"Safra não encontrada para atualização: $id")
            NotFound(Json.obj("message" -> "Safra não encontrada"))
        }.recover {
          case ex =>
            logger.error(s"Erro ao atualizar safra $id", ex)
            InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
        }
      }
    )
  }

  // DELETE /api/safras/:id
  def delete(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Deletando safra ID: $id")
    safraDAO.delete(id).map { result =>
      if (result > 0) {
        logger.info(s"Safra deletada: ID $id")
        Ok(Json.obj("message" -> "Safra deletada com sucesso"))
      } else {
        logger.warn(s"Safra não encontrada para deleção: $id")
        NotFound(Json.obj("message" -> "Safra não encontrada"))
      }
    }.recover {
      case ex =>
        logger.error(s"Erro ao deletar safra $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }
}