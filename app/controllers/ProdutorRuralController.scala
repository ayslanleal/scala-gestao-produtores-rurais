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
class ProdutorRuralController @Inject()(
                                         val controllerComponents: ControllerComponents,
                                         produtorDAO: ProdutorRuralDAO,
                                         validationService: ValidationService
                                       )(implicit ec: ExecutionContext) extends BaseController with Logging {

  // GET /api/produtores
  def list = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Listando produtores rurais")
    produtorDAO.list().map { produtores =>
      Ok(Json.toJson(produtores))
    }.recover {
      case ex =>
        logger.error("Erro ao listar produtores", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // GET /api/produtores/:id
  def get(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Buscando produtor rural ID: $id")
    produtorDAO.findById(id).map {
      case Some(produtor) => Ok(Json.toJson(produtor))
      case None =>
        logger.warn(s"Produtor rural não encontrado: $id")
        NotFound(Json.obj("message" -> "Produtor não encontrado"))
    }.recover {
      case ex =>
        logger.error(s"Erro ao buscar produtor $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // POST /api/produtores
  def create = Action(parse.json).async { implicit request =>
    logger.info("Criando novo produtor rural")
    request.body.validate[ProdutorRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para criação de produtor: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      produtorReq => {
        // Validações
        if (!validationService.validarDocumento(produtorReq.documento, produtorReq.tipoDocumento)) {
          logger.warn(s"Documento inválido: ${produtorReq.documento}")
          Future.successful(BadRequest(Json.obj("message" -> s"${produtorReq.tipoDocumento} inválido")))
        } else {
          // Verificar se já existe
          produtorDAO.findByDocumento(produtorReq.documento).flatMap {
            case Some(_) =>
              logger.warn(s"Documento já cadastrado: ${produtorReq.documento}")
              Future.successful(Conflict(Json.obj("message" -> "Documento já cadastrado")))
            case None =>
              val produtor = ProdutorRural(
                documento = produtorReq.documento,
                tipoDocumento = TipoDocumento.withName(produtorReq.tipoDocumento),
                nome = produtorReq.nome
              )
              produtorDAO.create(produtor).map { createdProdutor =>
                logger.info(s"Produtor rural criado com sucesso: ID ${createdProdutor.id}")
                Created(Json.toJson(createdProdutor))
              }
          }
        }
      }
    ).recover {
      case ex =>
        logger.error("Erro ao criar produtor rural", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // PUT /api/produtores/:id
  def update(id: Long) = Action(parse.json).async { implicit request =>
    logger.info(s"Atualizando produtor rural ID: $id")
    request.body.validate[ProdutorRequest].fold(
      errors => {
        logger.warn(s"Dados inválidos para atualização: $errors")
        Future.successful(BadRequest(Json.obj("message" -> "Dados inválidos", "errors" -> JsError.toJson(errors))))
      },
      produtorReq => {
        if (!validationService.validarDocumento(produtorReq.documento, produtorReq.tipoDocumento)) {
          logger.warn(s"Documento inválido na atualização: ${produtorReq.documento}")
          Future.successful(BadRequest(Json.obj("message" -> s"${produtorReq.tipoDocumento} inválido")))
        } else {
          val produtor = ProdutorRural(
            documento = produtorReq.documento,
            tipoDocumento = TipoDocumento.withName(produtorReq.tipoDocumento),
            nome = produtorReq.nome
          )
          produtorDAO.update(id, produtor).map {
            case Some(updatedProdutor) =>
              logger.info(s"Produtor rural atualizado: ID $id")
              Ok(Json.toJson(updatedProdutor))
            case None =>
              logger.warn(s"Produtor não encontrado para atualização: $id")
              NotFound(Json.obj("message" -> "Produtor não encontrado"))
          }
        }
      }
    ).recover {
      case ex =>
        logger.error(s"Erro ao atualizar produtor $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }

  // DELETE /api/produtores/:id
  def delete(id: Long) = Action.async { implicit request: Request[AnyContent] =>
    logger.info(s"Deletando produtor rural ID: $id")
    produtorDAO.delete(id).map { result =>
      if (result > 0) {
        logger.info(s"Produtor rural deletado: ID $id")
        Ok(Json.obj("message" -> "Produtor deletado com sucesso"))
      } else {
        logger.warn(s"Produtor não encontrado para deleção: $id")
        NotFound(Json.obj("message" -> "Produtor não encontrado"))
      }
    }.recover {
      case ex =>
        logger.error(s"Erro ao deletar produtor $id", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }
}