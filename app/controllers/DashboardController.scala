package controllers

import dao._
import models._
import play.api._
import play.api.libs.json._
import play.api.mvc._

import javax.inject._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class DashboardController @Inject()(
                                     val controllerComponents: ControllerComponents,
                                     fazendaDAO: FazendaDAO,
                                     culturaDAO: CulturaPlantadaDAO
                                   )(implicit ec: ExecutionContext) extends BaseController with Logging {

  // GET /api/dashboard
  def dashboard = Action.async { implicit request: Request[AnyContent] =>
    logger.info("Gerando dados do dashboard")

    val futureResult = for {
      totalFazendas <- fazendaDAO.countTotal()
      totalHectares <- fazendaDAO.sumAreaTotal()
      fazendasPorEstado <- fazendaDAO.groupByEstado()
      culturasPorTipo <- culturaDAO.groupByCultura()
      usoSolo <- fazendaDAO.sumAreasByTipo()
    } yield {
      val dashboard = DashboardData(
        totalFazendas = totalFazendas,
        totalHectares = totalHectares,
        fazendasPorEstado = fazendasPorEstado,
        culturasPorTipo = culturasPorTipo,
        usoSolo = usoSolo
      )
      logger.info("Dashboard gerado com sucesso")
      Ok(Json.toJson(dashboard))
    }

    futureResult.recover {
      case ex =>
        logger.error("Erro ao gerar dashboard", ex)
        InternalServerError(Json.obj("message" -> "Erro interno do servidor"))
    }
  }
}