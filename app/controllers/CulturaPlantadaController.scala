package controllers

import dao._
import models._
import play.api._
import play.api.libs.json._
import play.api.mvc._

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CulturaPlantadaController @Inject()(
                                           val controllerComponents: ControllerComponents,
                                           culturaDAO: CulturaPlantadaDAO,
                                           fazendaDAO: FazendaDAO,
                                           safraDAO: SafraDAO
                                         )(implicit ec: ExecutionContext) extends BaseController with Logging {

  // GET /api/culturas
  def list = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Listando culturas plantadas")
    culturaDAO.list().map { culturas =>
      Ok(Json.toJson(culturas))
    }.recover {
      case ex =>
        logger.error("Erro ao listar culturas", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/culturas/:id
  def get(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Buscando cultura plantada ID: $id")
    culturaDAO.findById(id).map {
      case Some(cultura) => Ok(Json.toJson(cultura))
      case None =>
        logger.warn(s"Cultura plantada não encontrada: $id")
        NotFound(Json.obj("message" -> "Cultura não encontrada"))
    }.recover {
      case ex =>
        logger.error(s"Erro ao buscar cultura $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/fazendas/:fazendaId/culturas
  def listByFazenda(fazendaId: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Listando culturas da fazenda ID: $fazendaId")
    culturaDAO.findByFazenda(fazendaId).map { culturas =>
      Ok(Json.toJson(culturas))
    }.recover {
      case ex =>
        logger.error(s"Erro ao listar culturas da fazenda $fazendaId", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/safras/:safraId/culturas
  def listBySafra(safraId: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Listando culturas da safra ID: $safraId")
    culturaDAO.findBySafra(safraId).map { culturas =>
      Ok(Json.toJson(culturas))
    }.recover {
      case ex =>
        logger.error(s"Erro ao listar culturas da safra $safraId", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // POST /api/culturas
  def create = Action(parse.json).async { implicit request =>
    logger.info("Criando nova cultura plantada")
    request.body.validate[CulturaPlantadaRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para criação de cultura: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      culturaReq => {
        // Verificar se fazenda e safra existem
        for {
          fazendaOpt <- fazendaDAO.findById(culturaReq.fazendaId)
          safraOpt <- safraDAO.findById(culturaReq.safraId)
          result <- (fazendaOpt, safraOpt) match {
            case (None, _) =>
              logger.warn(s"Fazenda não encontrada: ${culturaReq.fazendaId}")
              Future.successful(BadRequest(Json.obj("message" -> "Fazenda não encontrada")))
            case (_, None) =>
              logger.warn(s"Safra não encontrada: ${culturaReq.safraId}")
              Future.successful(BadRequest(Json.obj("message" -> "Safra não encontrada")))
            case (Some(fazenda), Some(_)) =>
              // Verificar se a área plantada não excede a área agricultável
              if (culturaReq.areaPlantada > fazenda.areaAgricultavel) {
                logger.warn("Área plantada excede área agricultável")
                Future.successful(BadRequest(Json.obj("message" -> "Área plantada não pode exceder a área agricultável da fazenda")))
              } else {
                val cultura = CulturaPlantada(
                  fazendaId = culturaReq.fazendaId,
                  safraId = culturaReq.safraId,
                  cultura = culturaReq.cultura,
                  areaPlantada = culturaReq.areaPlantada
                )
                culturaDAO.create(cultura).map { createdCultura =>
                  logger.info(s"Cultura plantada criada com sucesso: ID ${createdCultura.id}")
                  Created(Json.toJson(createdCultura))
                }.recover {
                  case ex =>
                    logger.error("Erro ao criar cultura plantada", ex)
                    InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
                }
              }
          }
        } yield result
      }
    )
  }

  // PUT /api/culturas/:id
  def update(id: Long) = Action(parse.json).async { implicit request =>
    logger.info(s"Atualizando cultura plantada ID: $id")
    request.body.validate[CulturaPlantadaRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para atualização de cultura: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      culturaReq => {
        val cultura = CulturaPlantada(
          fazendaId = culturaReq.fazendaId,
          safraId = culturaReq.safraId,
          cultura = culturaReq.cultura,
          areaPlantada = culturaReq.areaPlantada
        )
        culturaDAO.update(id, cultura).map {
          case Some(updatedCultura) =>
            logger.info(s"Cultura plantada atualizada: ID $id")
            Ok(Json.toJson(updatedCultura))
          case None =>
            logger.warn(s"Cultura não encontrada para atualização: $id")
            NotFound(Json.obj("message" -> "Cultura não encontrada"))
        }.recover {
          case ex =>
            logger.error(s"Erro ao atualizar cultura $id", ex)
            InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
        }
      }
    )
  }

  // DELETE /api/culturas/:id
  def delete(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Deletando cultura plantada ID: $id")
    culturaDAO.delete(id).map { result =>
      if (result > 0) {
        logger.info(s"Cultura plantada deletada: ID $id")
        Ok(Json.obj("message" -> "Cultura deletada com sucesso"))
      } else {
        logger.warn(s"Cultura não encontrada para deleção: $id")
        NotFound(Json.obj("message" -> "Cultura não encontrada"))
      }
    }.recover {
      case ex =>
        logger.error(s"Erro ao deletar cultura $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }
}