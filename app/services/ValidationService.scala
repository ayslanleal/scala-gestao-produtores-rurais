package services

import javax.inject.Singleton

@Singleton
class ValidationService {

  /**
   * Valida CPF
   */
  def validarCPF(cpf: String): Boolean = {
    val cpfLimpo = cpf.replaceAll("[^0-9]", "")

    if (cpfLimpo.length != 11 || cpfLimpo.forall(_ == cpfLimpo.head)) {
      return false
    }

    def calcularDigito(cpf: String, pesos: List[Int]): Int = {
      val soma = cpf.zip(pesos).map { case (char, peso) => char.asDigit * peso }.sum
      val resto = soma % 11
      if (resto < 2) 0 else 11 - resto
    }

    val digitos = cpfLimpo.take(9)
    val digito1 = calcularDigito(digitos, (10 to 2 by -1).toList)
    val digito2 = calcularDigito(digitos + digito1, (11 to 2 by -1).toList)

    cpfLimpo.endsWith(s"$digito1$digito2")
  }

  /**
   * Valida CNPJ
   */
  def validarCNPJ(cnpj: String): Boolean = {
    val cnpjLimpo = cnpj.replaceAll("[^0-9]", "")

    if (cnpjLimpo.length != 14 || cnpjLimpo.forall(_ == cnpjLimpo.head)) {
      return false
    }

    def calcularDigito(cnpj: String, pesos: List[Int]): Int = {
      val soma = cnpj.zip(pesos).map { case (char, peso) => char.asDigit * peso }.sum
      val resto = soma % 11
      if (resto < 2) 0 else 11 - resto
    }

    val digitos = cnpjLimpo.take(12)
    val peso1 = List(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
    val peso2 = List(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)

    val digito1 = calcularDigito(digitos, peso1)
    val digito2 = calcularDigito(digitos + digito1, peso2)

    cnpjLimpo.endsWith(s"$digito1$digito2")
  }

  /**
   * Valida documento (CPF ou CNPJ)
   */
  def validarDocumento(documento: String, tipo: String): Boolean = {
    tipo.toUpperCase match {
      case "CPF" => validarCPF(documento)
      case "CNPJ" => validarCNPJ(documento)
      case _ => false
    }
  }

  /**
   * Valida se a soma das áreas não ultrapassa a área total
   */
  def validarAreas(areaTotal: BigDecimal, areaAgricultavel: BigDecimal, areaVegetacao: BigDecimal): Boolean = {
    areaTotal >= (areaAgricultavel + areaVegetacao)
  }

  /**
   * Valida se o estado brasileiro é válido
   */
  def validarEstado(estado: String): Boolean = {
    val estadosBrasileiros = Set(
      "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO",
      "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
      "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    )
    estadosBrasileiros.contains(estado.toUpperCase)
  }
}