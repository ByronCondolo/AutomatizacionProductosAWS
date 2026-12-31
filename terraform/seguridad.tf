# ---------- Tres Security Groups independientes ----------
resource "aws_security_group" "alb" {
  name        = "productos-sg-alb"
  description = "Balanceador publico"
  vpc_id      = data.aws_vpc.principal.id
  tags        = { Name = "productos-sg-alb" }
}

resource "aws_security_group" "ec2" {
  name        = "productos-sg-ec2"
  description = "Instancias de la API"
  vpc_id      = data.aws_vpc.principal.id
  tags        = { Name = "productos-sg-ec2" }
}

resource "aws_security_group" "rds" {
  name        = "productos-sg-rds"
  description = "PostgreSQL"
  vpc_id      = data.aws_vpc.principal.id
  tags        = { Name = "productos-sg-rds" }
}

# ---------- ALB: entra HTTP desde internet, sale solo hacia EC2 ----------
resource "aws_vpc_security_group_ingress_rule" "alb_http" {
  security_group_id = aws_security_group.alb.id
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 80
  to_port           = 80
}

resource "aws_vpc_security_group_egress_rule" "alb_a_ec2" {
  security_group_id            = aws_security_group.alb.id
  referenced_security_group_id = aws_security_group.ec2.id
  ip_protocol                  = "tcp"
  from_port                    = 80
  to_port                      = 80
}

# ---------- EC2: Apache solo desde el ALB, SSH opcional desde tu IP ----------
resource "aws_vpc_security_group_ingress_rule" "ec2_http" {
  security_group_id            = aws_security_group.ec2.id
  referenced_security_group_id = aws_security_group.alb.id
  ip_protocol                  = "tcp"
  from_port                    = 80
  to_port                      = 80
}

resource "aws_vpc_security_group_ingress_rule" "ec2_ssh" {
  count             = var.cidr_ssh != "" ? 1 : 0
  security_group_id = aws_security_group.ec2.id
  cidr_ipv4         = var.cidr_ssh
  ip_protocol       = "tcp"
  from_port         = 22
  to_port           = 22
}

# Necesaria para instalar paquetes, clonar de Git y conectarse a RDS
resource "aws_vpc_security_group_egress_rule" "ec2_salida" {
  security_group_id = aws_security_group.ec2.id
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "-1"
}

# ---------- RDS: PostgreSQL solo desde las instancias ----------
resource "aws_vpc_security_group_ingress_rule" "rds_postgres" {
  security_group_id            = aws_security_group.rds.id
  referenced_security_group_id = aws_security_group.ec2.id
  ip_protocol                  = "tcp"
  from_port                    = 5432
  to_port                      = 5432
}
