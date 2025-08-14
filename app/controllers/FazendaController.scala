package controllers

import dao._
import models._
import services.ValidationService
import play.api._
import play.api.libs.json._
import play.api.mvc._

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}
import java.time.LocalDateTime

@Singleton
class FazendaController @Inject()(
                                   val controllerComponents: ControllerComponents,
                                   fazendaDAO: FazendaDAO,
                                   produtorDAO: ProdutorRuralDAO,
                                   validationService: ValidationService
                                 )(implicit ec: ExecutionContext) extends BaseController with Logging {

  // GET /api/fazendas
  def list = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Listando fazendas")
    fazendaDAO.list().map { fazendas =>
      Ok(Json.toJson(fazendas))
    }.recover {
      case ex =>
        logger.error("Erro ao listar fazendas", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/fazendas/:id
  def get(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Buscando fazenda ID: $id")
    fazendaDAO.findById(id).map {
      case Some(fazenda) => Ok(Json.toJson(fazenda))
      case None =>
        logger.warn(s"Fazenda não encontrada: $id")
        NotFound(Json.obj("message" -> "Fazenda não encontrada"))
    }.recover {
      case ex =>
        logger.error(s"Erro ao buscar fazenda $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/produtores/:produtorId/fazendas
  def listByProdutor(produtorId: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Listando fazendas do produtor ID: $produtorId")
    fazendaDAO.findByProdutor(produtorId).map { fazendas =>
      Ok(Json.toJson(fazendas))
    }.recover {
      case ex =>
        logger.error(s"Erro ao listar fazendas do produtor $produtorId", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // POST /api/fazendas
  def create = Action(parse.json).async { implicit request =>
    logger.info("Criando nova fazenda")
    request.body.validate[FazendaRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para criação de fazenda: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      fazendaReq => {
        // Validações
        if (!validationService.validarEstado(fazendaReq.estado)) {
          logger.warn(s"Estado inválido: ${fazendaReq.estado}")
          Future.successful(BadRequest(Json.obj("message" -> "Estado inválido")))
        } else if (!validationService.validarAreas(fazendaReq.areaTotal, fazendaReq.areaAgricultavel, fazendaReq.areaVegetacao)) {
          logger.warn("Soma das áreas agricultável e vegetação excede área total")
          Future.successful(BadRequest(Json.obj("message" -> "A soma das áreas agricultável e vegetação não pode exceder a área total")))
        } else {
          // Verificar se produtor existe
          produtorDAO.findById(fazendaReq.produtorId).flatMap {
            case None =>
              logger.warn(s"Produtor não encontrado: ${fazendaReq.produtorId}")
              Future.successful(BadRequest(Json.obj("message" -> "Produtor não encontrado")))
            case Some(_) =>
              val fazenda = Fazenda(
                produtorId = fazendaReq.produtorId,
                nome = fazendaReq.nome,
                cidade = fazendaReq.cidade,
                estado = fazendaReq.estado.toUpperCase,
                areaTotal = fazendaReq.areaTotal,
                areaAgricultavel = fazendaReq.areaAgricultavel,
                areaVegetacao = fazendaReq.areaVegetacao
              )
              fazendaDAO.create(fazenda).map { createdFazenda =>
                logger.info(s"Fazenda criada com sucesso: ID ${createdFazenda.id}")
                Created(Json.toJson(createdFazenda))
              }
          }
        }
      }
    ).recover {
      case ex =>
        logger.error("Erro ao criar fazenda", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // PUT /api/fazendas/:id
  def update(id: Long) = Action(parse.json).async { implicit request =>
    logger.info(s"Atualizando fazenda ID: $id")
    request.body.validate[FazendaRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para atualização de fazenda: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      fazendaReq => {
        if (!validationService.validarEstado(fazendaReq.estado)) {
          logger.warn(s"Estado inválido na atualização: ${fazendaReq.estado}")
          Future.successful(BadRequest(Json.obj("message" -> "Estado inválido")))
        } else if (!validationService.validarAreas(fazendaReq.areaTotal, fazendaReq.areaAgricultavel, fazendaReq.areaVegetacao)) {
          logger.warn("Áreas inválidas na atualização")
          Future.successful(BadRequest(Json.obj("message" -> "A soma das áreas agricultável e vegetação não pode exceder a área total")))
        } else {
          val fazenda = Fazenda(
            produtorId = fazendaReq.produtorId,
            nome = fazendaReq.nome,
            cidade = fazendaReq.cidade,
            estado = fazendaReq.estado.toUpperCase,
            areaTotal = fazendaReq.areaTotal,
            areaAgricultavel = fazendaReq.areaAgricultavel,
            areaVegetacao = fazendaReq.areaVegetacao
          )
          fazendaDAO.update(id, fazenda).map {
            case Some(updatedFazenda) =>
              logger.info(s"Fazenda atualizada: ID $id")
              Ok(Json.toJson(updatedFazenda))
            case None =>
              logger.warn(s"Fazenda não encontrada para atualização: $id")
              NotFound(Json.obj("message" -> "Fazenda não encontrada"))
          }
        }
      }
    ).recover {
      case ex =>
        logger.error(s"Erro ao atualizar fazenda $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // DELETE /api/fazendas/:id
  def delete(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Deletando fazenda ID: $id")
    fazendaDAO.delete(id).map { result =>
      if (result > 0) {
        logger.info(s"Fazenda deletada: ID $id")
        Ok(Json.obj("message" -> "Fazenda deletada com sucesso"))
      } else {
        logger.warn(s"Fazenda não encontrada para deleção: $id")
        NotFound(Json.obj("message" -> "Fazenda não encontrada"))
      }
    }.recover {
      case ex =>
        logger.error(s"Erro ao deletar fazenda $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }
}