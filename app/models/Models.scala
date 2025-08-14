package models

import play.api.libs.json._
import slick.jdbc.PostgresProfile.api._
import java.time.LocalDateTime

// Enum para tipos de documento
object TipoDocumento extends Enumeration {
  type TipoDocumento = Value
  val CPF, CNPJ = Value

  implicit val tipoDocumentoFormat: Format[TipoDocumento] = Format(
    Reads.enumNameReads(TipoDocumento),
    Writes.enumNameWrites
  )
}

// Modelo Produtor Rural
case class ProdutorRural(
                          id: Option[Long] = None,
                          documento: String, // CPF ou CNPJ
                          tipoDocumento: TipoDocumento.TipoDocumento,
                          nome: String,
                          criadoEm: LocalDateTime = LocalDateTime.now(),
                          atualizadoEm: LocalDateTime = LocalDateTime.now()
                        )

object ProdutorRural {
  implicit val localDateTimeFormat: Format[LocalDateTime] = Format(
    Reads.localDateTimeReads("yyyy-MM-dd'T'HH:mm:ss"),
    Writes.temporalWrites[LocalDateTime, String]("yyyy-MM-dd'T'HH:mm:ss")
  )
  implicit val produtorFormat: Format[ProdutorRural] = Json.format[ProdutorRural]
}

// Tabela Produtores
class ProdutorRuralTable(tag: Tag) extends Table[ProdutorRural](tag, "produtores_rurais") {
  implicit val tipoDocumentoMapper = MappedColumnType.base[TipoDocumento.TipoDocumento, String](
    e => e.toString,
    s => TipoDocumento.withName(s)
  )

  def id = column[Option[Long]]("id", O.PrimaryKey, O.AutoInc)
  def documento = column[String]("documento", O.Unique)
  def tipoDocumento = column[TipoDocumento.TipoDocumento]("tipo_documento")
  def nome = column[String]("nome")
  def criadoEm = column[LocalDateTime]("criado_em")
  def atualizadoEm = column[LocalDateTime]("atualizado_em")

  def * = (id, documento, tipoDocumento, nome, criadoEm, atualizadoEm) <> ((ProdutorRural.apply _).tupled, ProdutorRural.unapply)
}

// Modelo Fazenda (Propriedade Rural)
case class Fazenda(
                    id: Option[Long] = None,
                    produtorId: Long,
                    nome: String,
                    cidade: String,
                    estado: String,
                    areaTotal: BigDecimal, // em hectares
                    areaAgricultavel: BigDecimal,
                    areaVegetacao: BigDecimal,
                    criadoEm: LocalDateTime = LocalDateTime.now(),
                    atualizadoEm: LocalDateTime = LocalDateTime.now()
                  )

object Fazenda {
  implicit val localDateTimeFormat: Format[LocalDateTime] = Format(
    Reads.localDateTimeReads("yyyy-MM-dd'T'HH:mm:ss"),
    Writes.temporalWrites[LocalDateTime, String]("yyyy-MM-dd'T'HH:mm:ss")
  )
  implicit val fazendaFormat: Format[Fazenda] = Json.format[Fazenda]
}

// Tabela Fazendas
class FazendaTable(tag: Tag) extends Table[Fazenda](tag, "fazendas") {
  def id = column[Option[Long]]("id", O.PrimaryKey, O.AutoInc)
  def produtorId = column[Long]("produtor_id")
  def nome = column[String]("nome")
  def cidade = column[String]("cidade")
  def estado = column[String]("estado")
  def areaTotal = column[BigDecimal]("area_total")
  def areaAgricultavel = column[BigDecimal]("area_agricultavel")
  def areaVegetacao = column[BigDecimal]("area_vegetacao")
  def criadoEm = column[LocalDateTime]("criado_em")
  def atualizadoEm = column[LocalDateTime]("atualizado_em")

  def * = (id, produtorId, nome, cidade, estado, areaTotal, areaAgricultavel, areaVegetacao, criadoEm, atualizadoEm) <> ((Fazenda.apply _).tupled, Fazenda.unapply)

  def produtor = foreignKey("fk_fazenda_produtor", produtorId, TableQuery[ProdutorRuralTable])(_.id.get)
}

// Modelo Safra
case class Safra(
                  id: Option[Long] = None,
                  nome: String, // ex: "Safra 2021", "Safra 2022"
                  anoInicio: Int,
                  anoFim: Int,
                  ativa: Boolean = true,
                  criadoEm: LocalDateTime = LocalDateTime.now()
                )

object Safra {
  implicit val localDateTimeFormat: Format[LocalDateTime] = Format(
    Reads.localDateTimeReads("yyyy-MM-dd'T'HH:mm:ss"),
    Writes.temporalWrites[LocalDateTime, String]("yyyy-MM-dd'T'HH:mm:ss")
  )
  implicit val safraFormat: Format[Safra] = Json.format[Safra]
}

// Tabela Safras
class SafraTable(tag: Tag) extends Table[Safra](tag, "safras") {
  def id = column[Option[Long]]("id", O.PrimaryKey, O.AutoInc)
  def nome = column[String]("nome")
  def anoInicio = column[Int]("ano_inicio")
  def anoFim = column[Int]("ano_fim")
  def ativa = column[Boolean]("ativa")
  def criadoEm = column[LocalDateTime]("criado_em")

  def * = (id, nome, anoInicio, anoFim, ativa, criadoEm) <> ((Safra.apply _).tupled, Safra.unapply)
}

// Modelo Cultura Plantada
case class CulturaPlantada(
                            id: Option[Long] = None,
                            fazendaId: Long,
                            safraId: Long,
                            cultura: String, // Soja, Milho, Café, etc
                            areaPlantada: BigDecimal, // em hectares
                            criadoEm: LocalDateTime = LocalDateTime.now()
                          )

object CulturaPlantada {
  implicit val localDateTimeFormat: Format[LocalDateTime] = Format(
    Reads.localDateTimeReads("yyyy-MM-dd'T'HH:mm:ss"),
    Writes.temporalWrites[LocalDateTime, String]("yyyy-MM-dd'T'HH:mm:ss")
  )
  implicit val culturaPlantadaFormat: Format[CulturaPlantada] = Json.format[CulturaPlantada]
}

// Tabela Culturas Plantadas
class CulturaPlantadaTable(tag: Tag) extends Table[CulturaPlantada](tag, "culturas_plantadas") {
  def id = column[Option[Long]]("id", O.PrimaryKey, O.AutoInc)
  def fazendaId = column[Long]("fazenda_id")
  def safraId = column[Long]("safra_id")
  def cultura = column[String]("cultura")
  def areaPlantada = column[BigDecimal]("area_plantada")
  def criadoEm = column[LocalDateTime]("criado_em")

  def * = (id, fazendaId, safraId, cultura, areaPlantada, criadoEm) <> ((CulturaPlantada.apply _).tupled, CulturaPlantada.unapply)

  def fazenda = foreignKey("fk_cultura_fazenda", fazendaId, TableQuery[FazendaTable])(_.id.get)
  def safra = foreignKey("fk_cultura_safra", safraId, TableQuery[SafraTable])(_.id.get)
}

// DTOs para requests
case class ProdutorRequest(
                            documento: String,
                            tipoDocumento: String,
                            nome: String
                          )

object ProdutorRequest {
  implicit val produtorRequestFormat: Format[ProdutorRequest] = Json.format[ProdutorRequest]
}

case class FazendaRequest(
                           produtorId: Long,
                           nome: String,
                           cidade: String,
                           estado: String,
                           areaTotal: BigDecimal,
                           areaAgricultavel: BigDecimal,
                           areaVegetacao: BigDecimal
                         )

object FazendaRequest {
  implicit val fazendaRequestFormat: Format[FazendaRequest] = Json.format[FazendaRequest]
}

case class CulturaPlantadaRequest(
                                   fazendaId: Long,
                                   safraId: Long,
                                   cultura: String,
                                   areaPlantada: BigDecimal
                                 )

object CulturaPlantadaRequest {
  implicit val culturaPlantadaRequestFormat: Format[CulturaPlantadaRequest] = Json.format[CulturaPlantadaRequest]
}

// DTOs para dashboard
case class DashboardData(
                          totalFazendas: Long,
                          totalHectares: BigDecimal,
                          fazendasPorEstado: Map[String, Long],
                          culturasPorTipo: Map[String, BigDecimal],
                          usoSolo: Map[String, BigDecimal]
                        )

object DashboardData {
  implicit val dashboardDataFormat: Format[DashboardData] = Json.format[DashboardData]
}