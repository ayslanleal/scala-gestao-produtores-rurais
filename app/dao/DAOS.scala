package dao

import models._
import play.api.db.slick.DatabaseConfigProvider
import play.api.Logging
import slick.jdbc.JdbcProfile
import slick.jdbc.PostgresProfile.api._

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import java.time.LocalDateTime

@Singleton
class ProdutorRuralDAO @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) extends Logging {
  private val dbConfig = dbConfigProvider.get[JdbcProfile]
  import dbConfig._

  private val produtores = TableQuery[ProdutorRuralTable]

  def list(): Future[Seq[ProdutorRural]] = {
    logger.info("Listando todos os produtores rurais")
    db.run(produtores.result)
  }

  def findById(id: Long): Future[Option[ProdutorRural]] = {
    logger.info(s"Buscando produtor rural com ID: $id")
    db.run(produtores.filter(_.id === id).result.headOption)
  }

  def findByDocumento(documento: String): Future[Option[ProdutorRural]] = {
    logger.info(s"Buscando produtor rural com documento: ${documento.take(3)}***")
    db.run(produtores.filter(_.documento === documento).result.headOption)
  }

  def create(produtor: ProdutorRural): Future[ProdutorRural] = {
    logger.info(s"Criando novo produtor rural: ${produtor.nome}")
    val insertQuery = produtores returning produtores.map(_.id) into ((produtor, id) => produtor.copy(id = id))
    db.run(insertQuery += produtor)
  }

  def update(id: Long, produtor: ProdutorRural): Future[Option[ProdutorRural]] = {
    logger.info(s"Atualizando produtor rural ID: $id")
    val updatedProdutor = produtor.copy(id = Some(id), atualizadoEm = LocalDateTime.now())
    db.run(produtores.filter(_.id === id).update(updatedProdutor))
      .map(count => if (count > 0) Some(updatedProdutor) else None)
  }

  def delete(id: Long): Future[Int] = {
    logger.info(s"Deletando produtor rural ID: $id")
    db.run(produtores.filter(_.id === id).delete)
  }
}

@Singleton
class FazendaDAO @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) extends Logging {
  private val dbConfig = dbConfigProvider.get[JdbcProfile]
  import dbConfig._

  private val fazendas = TableQuery[FazendaTable]

  def list(): Future[Seq[Fazenda]] = {
    logger.info("Listando todas as fazendas")
    db.run(fazendas.result)
  }

  def findById(id: Long): Future[Option[Fazenda]] = {
    logger.info(s"Buscando fazenda com ID: $id")
    db.run(fazendas.filter(_.id === id).result.headOption)
  }

  def findByProdutor(produtorId: Long): Future[Seq[Fazenda]] = {
    logger.info(s"Buscando fazendas do produtor ID: $produtorId")
    db.run(fazendas.filter(_.produtorId === produtorId).result)
  }

  def create(fazenda: Fazenda): Future[Fazenda] = {
    logger.info(s"Criando nova fazenda: ${fazenda.nome}")
    val insertQuery = fazendas returning fazendas.map(_.id) into ((fazenda, id) => fazenda.copy(id = id))
    db.run(insertQuery += fazenda)
  }

  def update(id: Long, fazenda: Fazenda): Future[Option[Fazenda]] = {
    logger.info(s"Atualizando fazenda ID: $id")
    val updatedFazenda = fazenda.copy(id = Some(id), atualizadoEm = LocalDateTime.now())
    db.run(fazendas.filter(_.id === id).update(updatedFazenda))
      .map(count => if (count > 0) Some(updatedFazenda) else None)
  }

  def delete(id: Long): Future[Int] = {
    logger.info(s"Deletando fazenda ID: $id")
    db.run(fazendas.filter(_.id === id).delete)
  }

  // Métodos para dashboard
  def countTotal(): Future[Long] = {
    logger.info("Contando total de fazendas")
    db.run(fazendas.length.result.map(_.toLong))
  }

  def sumAreaTotal(): Future[BigDecimal] = {
    logger.info("Calculando soma total das áreas")
    db.run(fazendas.map(_.areaTotal).sum.result.map(_.getOrElse(BigDecimal(0))))
  }

  def groupByEstado(): Future[Map[String, Long]] = {
    logger.info("Agrupando fazendas por estado")
    db.run(
      fazendas
        .groupBy(_.estado)
        .map { case (estado, group) => (estado, group.length) }
        .result
    ).map(_.toMap.map { case (estado, count) => estado -> count.toLong })
  }

  def sumAreasByTipo(): Future[Map[String, BigDecimal]] = {
    logger.info("Calculando uso do solo")
    for {
      areaAgricultavel <- db.run(fazendas.map(_.areaAgricultavel).sum.result)
      areaVegetacao <- db.run(fazendas.map(_.areaVegetacao).sum.result)
    } yield Map(
      "Agricultável" -> areaAgricultavel.getOrElse(BigDecimal(0)),
      "Vegetação" -> areaVegetacao.getOrElse(BigDecimal(0))
    )
  }
}

@Singleton
class SafraDAO @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) extends Logging {
  private val dbConfig = dbConfigProvider.get[JdbcProfile]
  import dbConfig._

  private val safras = TableQuery[SafraTable]

  def list(): Future[Seq[Safra]] = {
    logger.info("Listando todas as safras")
    db.run(safras.result)
  }

  def findById(id: Long): Future[Option[Safra]] = {
    logger.info(s"Buscando safra com ID: $id")
    db.run(safras.filter(_.id === id).result.headOption)
  }

  def findActive(): Future[Seq[Safra]] = {
    logger.info("Buscando safras ativas")
    db.run(safras.filter(_.ativa === true).result)
  }

  def create(safra: Safra): Future[Safra] = {
    logger.info(s"Criando nova safra: ${safra.nome}")
    val insertQuery = safras returning safras.map(_.id) into ((safra, id) => safra.copy(id = id))
    db.run(insertQuery += safra)
  }

  def update(id: Long, safra: Safra): Future[Option[Safra]] = {
    logger.info(s"Atualizando safra ID: $id")
    val updatedSafra = safra.copy(id = Some(id))
    db.run(safras.filter(_.id === id).update(updatedSafra))
      .map(count => if (count > 0) Some(updatedSafra) else None)
  }

  def delete(id: Long): Future[Int] = {
    logger.info(s"Deletando safra ID: $id")
    db.run(safras.filter(_.id === id).delete)
  }
}

@Singleton
class CulturaPlantadaDAO @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) extends Logging {
  private val dbConfig = dbConfigProvider.get[JdbcProfile]
  import dbConfig._

  private val culturas = TableQuery[CulturaPlantadaTable]

  def list(): Future[Seq[CulturaPlantada]] = {
    logger.info("Listando todas as culturas plantadas")
    db.run(culturas.result)
  }

  def findById(id: Long): Future[Option[CulturaPlantada]] = {
    logger.info(s"Buscando cultura plantada com ID: $id")
    db.run(culturas.filter(_.id === id).result.headOption)
  }

  def findByFazenda(fazendaId: Long): Future[Seq[CulturaPlantada]] = {
    logger.info(s"Buscando culturas da fazenda ID: $fazendaId")
    db.run(culturas.filter(_.fazendaId === fazendaId).result)
  }

  def findBySafra(safraId: Long): Future[Seq[CulturaPlantada]] = {
    logger.info(s"Buscando culturas da safra ID: $safraId")
    db.run(culturas.filter(_.safraId === safraId).result)
  }

  def create(cultura: CulturaPlantada): Future[CulturaPlantada] = {
    logger.info(s"Criando nova cultura plantada: ${cultura.cultura}")
    val insertQuery = culturas returning culturas.map(_.id) into ((cultura, id) => cultura.copy(id = id))
    db.run(insertQuery += cultura)
  }

  def update(id: Long, cultura: CulturaPlantada): Future[Option[CulturaPlantada]] = {
    logger.info(s"Atualizando cultura plantada ID: $id")
    val updatedCultura = cultura.copy(id = Some(id))
    db.run(culturas.filter(_.id === id).update(updatedCultura))
      .map(count => if (count > 0) Some(updatedCultura) else None)
  }

  def delete(id: Long): Future[Int] = {
    logger.info(s"Deletando cultura plantada ID: $id")
    db.run(culturas.filter(_.id === id).delete)
  }


  def groupByCultura(): Future[Map[String, BigDecimal]] = {
    logger.info("Agrupando culturas por tipo")
    db.run(
      culturas
        .groupBy(_.cultura)
        .map { case (cultura, group) => (cultura, group.map(_.areaPlantada).sum) }
        .result
    ).map(_.toMap.map { case (cultura, area) => cultura -> area.getOrElse(BigDecimal(0)) })
  }
}