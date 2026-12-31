# Se usa la VPC por defecto de la cuenta: no hay que copiar IDs a mano
data "aws_vpc" "principal" {
  default = true
}

# Una subred pública por zona (a, b, c)
data "aws_subnets" "publicas" {
  filter {
    name   = "vpc-id"
    values = [data.aws_vpc.principal.id]
  }
  filter {
    name   = "default-for-az"
    values = ["true"]
  }
  filter {
    name   = "availability-zone"
    values = ["${var.region}a", "${var.region}b", "${var.region}c"]
  }
}

locals {
  subredes = sort(data.aws_subnets.publicas.ids)
}
