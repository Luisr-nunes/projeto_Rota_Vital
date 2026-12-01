# Rode na raiz do repositorio (PowerShell) ANTES de extrair o tar.
$ErrorActionPreference = "Continue"
$antigos = @(
    "rotavital/src/main/java/com/hemorede/dto/BolsaDisponivelResponse.java",
    "rotavital/src/main/java/com/hemorede/dto/ConsultaEstoqueResponse.java",
    "rotavital/src/main/java/com/hemorede/controller/EstoqueController.java",
    "rotavital/src/main/java/com/hemorede/domain/model/Bolsa.java",
    "rotavital/src/main/java/com/hemorede/repository/BolsaRepository.java",
    "rotavital/src/main/java/com/hemorede/domain/model/Estoque.java",
    "rotavital/src/main/java/com/hemorede/repository/EstoqueRepository.java",
    "rotavital/src/main/java/com/hemorede/service/EstoqueService.java",
    "rotavital/src/main/java/com/hemorede/service/ValidadeService.java",
    "rotavital/src/main/java/com/hemorede/estoque/api/ReservaEstoque.java",
    "rotavital/src/main/java/com/hemorede/estoque/application/service/ReservaEstoqueService.java",
    "rotavital/src/main/java/com/hemorede/algoritmos/FilaFEFO.java",
    "rotavital/src/main/java/com/hemorede/algoritmos/IndiceEstoque.java",
    "rotavital/src/main/java/com/hemorede/algoritmos/MatrizCompatibilidade.java",
    "rotavital/src/main/java/com/hemorede/domain/regras/RegraFEFO.java",
    "rotavital/src/main/java/com/hemorede/domain/regras/RegraValidadeBolsa.java",
    "rotavital/src/main/java/com/hemorede/domain/enums/StatusBolsa.java",
    "rotavital/src/test/java/com/hemorede/controller/EstoqueBolsasValidadeIntegrationTest.java",
    "rotavital/src/test/java/com/hemorede/controller/EstoqueControllerIntegrationTest.java",
    "rotavital/src/test/java/com/hemorede/service/ValidadeServiceTest.java",
    "rotavital/src/test/java/com/hemorede/estoque/application/service/ReservaEstoqueServiceTest.java",
    "rotavital/src/test/java/com/hemorede/algoritmos/MatrizCompatibilidadeTest.java",
    "rotavital/src/test/java/com/hemorede/domain/regras/RegraFEFOTest.java",
    "rotavital/src/test/java/com/hemorede/domain/regras/RegraValidadeBolsaTest.java",
    "rotavital/src/main/java/com/hemorede/estoque/application/service/CompatibilidadeSanguineaService.java"
)
foreach ($f in $antigos) { if (Test-Path $f) { Remove-Item $f -Force; Write-Host "removido: $f" } }
Write-Host "Pronto. Agora: tar xzf x1-estoque.tar.gz"
