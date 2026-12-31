resource "aws_db_subnet_group" "principal" {
  name       = "productos-db-subnets"
  subnet_ids = local.subredes
}

# Una sola instancia Single-AZ (no es un clúster)
resource "aws_db_instance" "postgres" {
  identifier        = "productos-db"
  engine            = "postgres"
  engine_version    = "16"
  instance_class    = "db.t3.micro"
  allocated_storage = 20
  storage_type      = "gp3"

  db_name  = var.db_nombre
  username = var.db_usuario
  password = var.db_password
  port     = 5432

  multi_az               = false
  publicly_accessible    = false
  db_subnet_group_name   = aws_db_subnet_group.principal.name
  vpc_security_group_ids = [aws_security_group.rds.id]

  backup_retention_period = 0
  skip_final_snapshot     = true
  deletion_protection     = false
}
